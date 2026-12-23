from fastapi.testclient import TestClient
from app.main import app
import os

client = TestClient(app)

def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["version"] == "7.0.0"

def test_missing_api_key_returns_503(monkeypatch):
    monkeypatch.delenv("XAI_API_KEY", raising=False)
    response = client.post("/v1/chat", json={"messages":[{"role":"user","content":"Hello"}]})
    assert response.status_code == 503
