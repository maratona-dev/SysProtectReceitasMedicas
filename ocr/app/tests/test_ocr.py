import io

from fastapi.testclient import TestClient
from PIL import Image

from main import app

client = TestClient(app)


def create_png() -> bytes:
    image = Image.new("RGB", (200, 80), color="white")

    buffer = io.BytesIO()
    image.save(buffer, format="PNG")

    return buffer.getvalue()


def test_health_deve_retornar_up():

    response = client.get("/health")

    assert response.status_code == 200
    assert response.json()["status"] == "UP"


def test_ocr_deve_rejeitar_formato_nao_suportado():

    response = client.post(
        "/api/ocr/extract",
        files={
            "file": (
                "document.pdf",
                b"fake-pdf",
                "application/pdf",
            )
        },
    )

    assert response.status_code == 415


def test_ocr_deve_rejeitar_imagem_invalida():

    response = client.post(
        "/api/ocr/extract",
        files={
            "file": (
                "image.png",
                b"not-an-image",
                "image/png",
            )
        },
    )

    assert response.status_code == 400


def test_ocr_deve_extrair_texto_de_imagem(monkeypatch):

    import app.routes.ocr as ocr_route

    monkeypatch.setattr(
        ocr_route,
        "extract_text",
        lambda image: "Receita médica teste",
    )

    response = client.post(
        "/api/ocr/extract",
        files={
            "file": (
                "prescricao.png",
                create_png(),
                "image/png",
            )
        },
    )

    assert response.status_code == 200

    data = response.json()

    assert data["text"] == "Receita médica teste"
    assert data["characters"] == len("Receita médica teste")