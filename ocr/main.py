
from fastapi import FastAPI

from app.routes.ocr import router as ocr_router

app = FastAPI(
    title="SysProtect OCR API",
    description=(
        "Medical prescription OCR service using Tesseract "
        "with image preprocessing for improved text recognition."
    ),
    version="1.1.0",
    docs_url="/docs",
    redoc_url="/redoc",
)

app.include_router(ocr_router)


@app.get("/health", tags=["Health"])
async def health():
    return {
        "status": "UP",
        "service": "sysprotect-ocr",
        "version": app.version,
        "engines": ["tesseract"],
        "features": [
            "printed-text-recognition",
            "image-preprocessing",
            "portuguese-language",
            "english-language",
        ],
    }
