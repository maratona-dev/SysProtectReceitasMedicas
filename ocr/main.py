from fastapi import FastAPI

from app.routes.ocr import router as ocr_router

app = FastAPI(
    title="SysProtect OCR API",
    description="OCR service using Tesseract for medical prescription text extraction.",
    version="1.0.0",
)

app.include_router(ocr_router)


@app.get("/health", tags=["Health"])
async def health():
    return {
        "status": "UP",
        "service": "sysprotect-ocr"
    }