import pytest
from app import app


@pytest.fixture()
def client(monkeypatch):
    monkeypatch.setenv("BACKEND_ACCESS_TOKEN", "test-access-token")
    monkeypatch.delenv("AI_PROVIDER_API_KEY", raising=False)
    monkeypatch.delenv("AI_BASE_URL", raising=False)
    monkeypatch.delenv("AI_MODEL", raising=False)

    app.config.update(TESTING=True)
    with app.test_client() as client:
        yield client


def test_health(client):
    response = client.get("/api/v1/health")
    assert response.status_code == 200
    assert response.get_json()["ok"] is True


def test_capabilities(client):
    response = client.get("/api/v1/capabilities")
    assert response.status_code == 200
    assert response.get_json()["text_generation_ready"] is False


def test_auth_required(client):
    response = client.post(
        "/api/v1/generate/text",
        json={"mode": "story", "prompt": "An original story"}
    )
    assert response.status_code == 401


def test_invalid_mode(client):
    response = client.post(
        "/api/v1/generate/text",
        headers={"Authorization": "Bearer test-access-token"},
        json={"mode": "video", "prompt": "Make a video"}
    )
    assert response.status_code == 400


def test_provider_not_configured(client):
    response = client.post(
        "/api/v1/generate/text",
        headers={"Authorization": "Bearer test-access-token"},
        json={"mode": "lyrics", "prompt": "An original song"}
    )
    assert response.status_code == 503
    assert response.get_json()["error"] == "ai_provider_not_configured"


def test_invalid_token(client):
    response = client.post(
        "/api/v1/generate/text",
        headers={"Authorization": "Bearer wrong-token"},
        json={"mode": "story", "prompt": "Original story"}
    )
    assert response.status_code == 401


def test_missing_backend_token_configuration(client, monkeypatch):
    monkeypatch.delenv("BACKEND_ACCESS_TOKEN", raising=False)
    response = client.post(
        "/api/v1/generate/text",
        headers={"Authorization": "Bearer test-access-token"},
        json={"mode": "story", "prompt": "Original story"}
    )
    assert response.status_code == 503
    assert response.get_json()["error"] == "backend_auth_not_configured"


def test_empty_prompt(client):
    response = client.post(
        "/api/v1/generate/text",
        headers={"Authorization": "Bearer test-access-token"},
        json={"mode": "lyrics", "prompt": "   "}
    )
    assert response.status_code == 400


def test_prompt_too_long(client):
    response = client.post(
        "/api/v1/generate/text",
        headers={"Authorization": "Bearer test-access-token"},
        json={"mode": "story", "prompt": "A" * 6001}
    )
    assert response.status_code == 413


def test_lyrics_generation_success(client, monkeypatch):
    import app as backend

    monkeypatch.setenv("AI_PROVIDER_API_KEY", "test-key")
    monkeypatch.setenv("AI_BASE_URL", "https://example.test/v1")
    monkeypatch.setenv("AI_MODEL", "test-model")

    class FakeResponse:
        def raise_for_status(self):
            pass

        def json(self):
            return {
                "choices": [{
                    "message": {"content": "Original test song lyrics"}
                }]
            }

    def fake_post(*args, **kwargs):
        assert args[0] == "https://example.test/v1/chat/completions"
        assert kwargs["json"]["model"] == "test-model"
        return FakeResponse()

    monkeypatch.setattr(backend.requests, "post", fake_post)

    response = client.post(
        "/api/v1/generate/text",
        headers={"Authorization": "Bearer test-access-token"},
        json={"mode": "lyrics", "prompt": "Write an original song"}
    )

    assert response.status_code == 200
    assert response.get_json()["text"] == "Original test song lyrics"


def test_story_generation_success(client, monkeypatch):
    import app as backend

    monkeypatch.setenv("AI_PROVIDER_API_KEY", "test-key")
    monkeypatch.setenv("AI_BASE_URL", "https://example.test/v1")
    monkeypatch.setenv("AI_MODEL", "test-model")

    class FakeResponse:
        def raise_for_status(self):
            pass

        def json(self):
            return {
                "choices": [{
                    "message": {"content": "An original fictional story"}
                }]
            }

    monkeypatch.setattr(
        backend.requests, "post",
        lambda *args, **kwargs: FakeResponse()
    )

    response = client.post(
        "/api/v1/generate/text",
        headers={"Authorization": "Bearer test-access-token"},
        json={"mode": "story", "prompt": "Write a mystery story"}
    )

    assert response.status_code == 200
    assert response.get_json()["text"] == "An original fictional story"
