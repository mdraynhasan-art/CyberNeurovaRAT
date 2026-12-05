from flask import Flask, jsonify, request, send_from_directory
from flask_socketio import SocketIO, emit
import threading
import socket
import json
import os

app = Flask(__name__, static_folder='dashboard', static_url_path='')
socketio = SocketIO(app, cors_allowed_origins="*")

# Store active clients
active_clients = {}

@app.route('/')
def index():
    return send_from_directory('dashboard', 'index.html')

@app.route('/api/status')
def status():
    return jsonify({
        "online_clients": len(active_clients),
        "client_ids": list(active_clients.keys())
    })

# --- WebSocket Handler ---

@socketio.on('connect')
def handle_connect():
    print(f"[+] New WebSocket Client Connected: {request.sid}")
    active_clients[request.sid] = {"protocol": "websocket"}
    emit('status', {"message": "Connected to C2"})

@socketio.on('disconnect')
def handle_disconnect():
    print(f"[-] Client Disconnected: {request.sid}")
    if request.sid in active_clients:
        del active_clients[request.sid]

@socketio.on('message')
def handle_message(data):
    """Handles incoming encrypted/JSON data from Android app."""
    try:
        # Assuming data is a JSON string
        payload = json.loads(data) if isinstance(data, str) else data
        print(f"[<] Received from {request.sid}: {payload}")
        
        # Forward to dashboard or process logic
        socketio.emit('client_data', {"client_id": request.sid, "data": payload}, to=request.sid)
        
    except Exception as e:
        print(f"[!] Error processing message: {str(e)}")

# --- Raw TCP Handler (Threaded) ---

def tcp_server(host='0.0.0.0', port=8080):
    server = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    server.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    try:
        server.bind((host, port))
        server.listen(5)
        print(f"[+] TCP Server Listening on {host}:{port}")
        
        while True:
            client_socket, addr = server.accept()
            print(f"[+] TCP Client Connected: {addr}")
            
            # Assign a unique ID to TCP clients
            client_id = f"tcp_{addr[0]}_{addr[1]}"
            active_clients[client_id] = {"protocol": "tcp", "socket": client_socket}
            
            def handle_tcp_client(c_sock, c_id):
                try:
                    while True:
                        data = c_sock.recv(4096)
                        if not data:
                            break
                        try:
                            payload = json.loads(data.decode('utf-8'))
                            print(f"[<] Received TCP from {c_id}: {payload}")
                            # In a full implementation, you'd forward this to the dashboard via SocketIO
                        except json.JSONDecodeError:
                            pass
                except Exception as e:
                    print(f"[!] TCP Error: {str(e)}")
                finally:
                    if c_id in active_clients:
                        del active_clients[c_id]
                    c_sock.close()
                    print(f"[-] TCP Client Disconnected: {c_id}")

            thread = threading.Thread(target=handle_tcp_client, args=(client_socket, client_id))
            thread.daemon = True
            thread.start()
    except Exception as e:
        print(f"[!] TCP Server Error: {str(e)}")
    finally:
        server.close()

if __name__ == '__main__':
    # Start TCP Server in a separate thread
    tcp_thread = threading.Thread(target=tcp_server, daemon=True)
    tcp_thread.start()
    
    # Start Flask/WebSocket Server
    print("[*] Starting C2 Dashboard on http://localhost:5000")
    socketio.run(app, host='0.0.0.0', port=5000, debug=False)
