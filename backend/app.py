import os
import secrets
from functools import wraps

import requests
from flask import Flask, jsonify, request

app = Flask(__name__)
app.config["MAX_CONTENT_LENGTH"] = 64 * 1024


def configured(name):
    return bool(os.getenv(name, "").strip())


def require_token(fn):
    @wraps(fn)
    def wrapped(*args, **kwargs):
        expected = os.getenv("BACKEND_ACCESS_TOKEN", "").strip()
        auth = request.headers.get("Authorization", "")
        scheme, _, token = auth.partition(" ")

        if not expected:
            return jsonify({"error": "backend_auth_not_configured"}), 503

        if scheme.lower() != "bearer" or not secrets.compare_digest(token, expected):
            return jsonify({"error": "unauthorized"}), 401

        return fn(*args, **kwargs)
    return wrapped


@app.get("/api/v1/health")
def health():
    return jsonify({
        "ok": True,
        "service": "PK Movie AI Studio Backend",
        "version": "0.1.0",
        "provider_configured": configured("AI_PROVIDER_API_KEY")
    })


@app.get("/api/v1/capabilities")
def capabilities():
    return jsonify({
        "modules": {
            "music_studio": "on_device",
            "ai_lyrics": "text_provider_required",
            "ai_story": "text_provider_required",
            "3d_characters": "pending",
            "ai_scenes": "pending",
            "ai_video": "video_provider_required",
            "beat_sync": "pending",
            "video_editing": "pending",
            "mp4_export": "pending"
        },
        "text_generation_ready": all(configured(k) for k in (
            "AI_PROVIDER_API_KEY", "AI_BASE_URL", "AI_MODEL"
        )),
        "video_generation_ready": False
    })


@app.post("/api/v1/generate/text")
@require_token
def generate_text():
    body = request.get_json(silent=True) or {}
    mode = body.get("mode")
    prompt = body.get("prompt")

    if mode not in ("lyrics", "story"):
        return jsonify({"error": "mode_must_be_lyrics_or_story"}), 400

    if not isinstance(prompt, str) or not prompt.strip():
        return jsonify({"error": "prompt_required"}), 400

    if len(prompt) > 6000:
        return jsonify({"error": "prompt_too_long"}), 413

    api_key = os.getenv("AI_PROVIDER_API_KEY", "").strip()
    base_url = os.getenv("AI_BASE_URL", "").strip().rstrip("/")
    model = os.getenv("AI_MODEL", "").strip()

    if not all((api_key, base_url, model)):
        return jsonify({"error": "ai_provider_not_configured"}), 503

    system_prompt = (
        "Create original creative content. Do not reproduce copyrighted "
        "lyrics or imitate a living artist."
    )

    if mode == "lyrics":
        system_prompt += " Write original song lyrics."
    else:
        system_prompt += " Write an original fictional story."

    try:
        response = requests.post(
            base_url + "/chat/completions",
            headers={
                "Authorization": "Bearer " + api_key,
                "Content-Type": "application/json"
            },
            json={
                "model": model,
                "messages": [
                    {"role": "system", "content": system_prompt},
                    {"role": "user", "content": prompt.strip()}
                ],
                "temperature": 0.8
            },
            timeout=(10, 90)
        )
        response.raise_for_status()
        data = response.json()
        result = data["choices"][0]["message"]["content"]

        if not isinstance(result, str) or not result.strip():
            raise ValueError("Empty provider response")

        return jsonify({
            "ok": True,
            "mode": mode,
            "text": result.strip()
        })

    except requests.Timeout:
        return jsonify({"error": "provider_timeout"}), 504
    except (requests.RequestException, ValueError, KeyError, IndexError):
        app.logger.exception("AI provider request failed")
        return jsonify({"error": "provider_request_failed"}), 502


@app.errorhandler(413)
def too_large(_error):
    return jsonify({"error": "request_too_large"}), 413


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=int(os.getenv("PORT", "8000")))
