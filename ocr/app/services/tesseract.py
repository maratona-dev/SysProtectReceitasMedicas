
import cv2
import numpy as np
import pytesseract

from PIL import Image


def preprocess_image(image: Image.Image) -> np.ndarray:
    image = image.convert("RGB")

    image_array = np.array(image)

    gray = cv2.cvtColor(
        image_array,
        cv2.COLOR_RGB2GRAY,
    )

    height, width = gray.shape

    if width < 2000:
        scale = min(2.0, 2000 / width)

        gray = cv2.resize(
            gray,
            None,
            fx=scale,
            fy=scale,
            interpolation=cv2.INTER_CUBIC,
        )

    clahe = cv2.createCLAHE(
        clipLimit=2.0,
        tileGridSize=(8, 8),
    )

    enhanced = clahe.apply(gray)

    denoised = cv2.fastNlMeansDenoising(
        enhanced,
        None,
        h=10,
        templateWindowSize=7,
        searchWindowSize=21,
    )

    return denoised


def extract_text(image: Image.Image) -> str:
    processed_image = preprocess_image(image)

    return pytesseract.image_to_string(
        processed_image,
        lang="por+eng",
        config="--oem 1 --psm 11",
    ).strip()
