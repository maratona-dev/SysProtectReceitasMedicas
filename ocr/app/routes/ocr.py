import io

from fastapi import APIRouter, File, HTTPException, UploadFile, status
from PIL import Image, UnidentifiedImageError

from app.schemas.ocr_response import OCRResponse
from app.services.tesseract import extract_text

router = APIRouter(
    prefix="/api/ocr",
    tags=["OCR"],
)

MAX_FILE_SIZE = 10 * 1024 * 1024

ALLOWED_CONTENT_TYPES = {
    "image/png",
    "image/jpeg",
    "image/tiff",
    "image/bmp",
}


@router.post(
    "/extract",
    response_model=OCRResponse,
    status_code=status.HTTP_200_OK,
)
async def extract_prescription(file: UploadFile = File(...)):

    if file.content_type not in ALLOWED_CONTENT_TYPES:
        raise HTTPException(
            status_code=415,
            detail="Unsupported image format.",
        )

    content = await file.read(MAX_FILE_SIZE + 1)

    if not content:
        raise HTTPException(
            status_code=400,
            detail="The uploaded file is empty.",
        )

    if len(content) > MAX_FILE_SIZE:
        raise HTTPException(
            status_code=413,
            detail="Maximum upload size is 10 MB.",
        )

    try:
        image = Image.open(io.BytesIO(content))
        image.verify()

        image = Image.open(io.BytesIO(content))
        image.load()

    except (UnidentifiedImageError, OSError, ValueError):
        raise HTTPException(
            status_code=400,
            detail="The uploaded file is not a valid image.",
        )

    try:
        extracted_text = extract_text(image)

    except Exception:
        raise HTTPException(
            status_code=500,
            detail="OCR processing failed.",
        )

    return OCRResponse(
        filename=file.filename or "uploaded-image",
        language="por+eng",
        text=extracted_text,
        characters=len(extracted_text),
    )