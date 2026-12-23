import os
import httpx
from fastapi import FastAPI, HTTPException, Header
from pydantic import BaseModel, Field

app = FastAPI(title="Fahim Assistant Secure AI Gateway", version="8.0.0")
XAI_URL = os.getenv("XAI_BASE_URL", "https://api.x.ai/v1/chat/completions")
XAI_MODEL = os.getenv("XAI_MODEL", "grok-2-latest")

class ChatRequest(BaseModel):
    messages: list[dict] = Field(min_length=1, max_length=40)

class ChatResponse(BaseModel):
    reply: str

@app.get("/health")
async def health():
    return {"status": "ok", "version": "8.0.0"}

@app.post("/v1/chat", response_model=ChatResponse)
async def chat(payload: ChatRequest, authorization: str | None = Header(default=None)):
    # Production deployment MUST validate a user token here. The optional header
    # is deliberately not treated as authentication in this sample.
    api_key = os.getenv("XAI_API_KEY")
    if not api_key:
        raise HTTPException(status_code=503, detail="AI provider is not configured")
    body = {"model": XAI_MODEL, "messages": payload.messages, "temperature": 0.4}
    headers = {"Authorization": f"Bearer {api_key}", "Content-Type": "application/json"}
    try:
        async with httpx.AsyncClient(timeout=60) as client:
            response = await client.post(XAI_URL, json=body, headers=headers)
    except httpx.HTTPError:
        raise HTTPException(status_code=502, detail="AI provider connection failed")
    if response.status_code >= 400:
        raise HTTPException(status_code=502, detail="AI provider returned an error")
    try:
        data = response.json()
        reply = data["choices"][0]["message"]["content"]
        if isinstance(reply, list):
            reply = "".join(part.get("text", "") for part in reply if isinstance(part, dict))
        return ChatResponse(reply=str(reply))
    except (KeyError, IndexError, TypeError, ValueError):
        raise HTTPException(status_code=502, detail="Invalid AI provider response")
