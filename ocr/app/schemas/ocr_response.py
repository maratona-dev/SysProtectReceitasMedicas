from pydantic import BaseModel

class OCRResponse(BaseModel):
    filename: str
    language: str
    text: str
    characters: int