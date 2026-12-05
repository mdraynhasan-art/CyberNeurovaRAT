import json
from datetime import datetime

class CommandRouter:
    def __init__(self):
        self.client_registry = {}

    def register_client(self, client_id: str, protocol: str):
        self.client_registry[client_id] = {
            "protocol": protocol,
            "last_seen": datetime.now()
        }

    def unregister_client(self, client_id: str):
        if client_id in self.client_registry:
            del self.client_registry[client_id]

    def build_command(self, action: str, **kwargs) -> str:
        """
        Builds a JSON command payload to send to the Android client.
        """
        payload = {
            "action": action,
            "timestamp": int(datetime.now().timestamp()),
            "data": kwargs
        }
        return json.dumps(payload)

    def get_online_clients(self):
        return list(self.client_registry.keys())

# Singleton instance
router = CommandRouter()
