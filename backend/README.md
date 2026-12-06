# PK Movie AI Studio Backend

## Local setup

1. Install dependencies:
   python -m pip install -r requirements.txt

2. Copy `.env.example` to `.env`.

3. Set a strong `BACKEND_ACCESS_TOKEN`.

4. Configure `AI_PROVIDER_API_KEY`, `AI_BASE_URL`, and `AI_MODEL`
   using a compatible AI provider.

5. Start the service:
   python app.py

## API

- GET /api/v1/health
- GET /api/v1/capabilities
- POST /api/v1/generate/text

Never commit `.env` or expose provider API keys in the Android app.
