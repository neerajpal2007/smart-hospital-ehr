from functools import lru_cache
from pathlib import Path
from typing import Any

import joblib
import pandas as pd
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field


MODEL_PATH = Path(__file__).resolve().parents[1] / "models" / "readmission_pipeline.joblib"

app = FastAPI(
    title="Smart Hospital ML Service",
    description=(
        "Research prototype for estimating 30-day hospital readmission "
        "risk from encounter features."
    ),
    version="1.1.0",
)


class PredictionRequest(BaseModel):
    features: dict[str, Any] = Field(
        ...,
        description=(
            "Encounter features matching the UCI training dataset. "
            "Missing fields are imputed by the trained preprocessing pipeline."
        ),
    )
    threshold: float = Field(
        default=0.5,
        ge=0.0,
        le=1.0,
        description="Probability threshold used to classify a positive prediction.",
    )


@lru_cache(maxsize=1)
def load_model():
    if not MODEL_PATH.exists():
        raise FileNotFoundError(
            f"Trained model not found at {MODEL_PATH}. "
            "Run: python -m scripts.train_model"
        )
    return joblib.load(MODEL_PATH)


@app.get("/")
def root():
    return {
        "message": "Smart Hospital Patient Risk Prediction API",
        "docs": "/docs",
    }


@app.get("/health")
def health_check():
    return {
        "status": "UP",
        "service": "smart-hospital-ml-service",
        "model_file_available": MODEL_PATH.exists(),
    }


@app.post("/predict")
def predict_readmission(request: PredictionRequest):
    try:
        model = load_model()
    except FileNotFoundError as exc:
        raise HTTPException(status_code=503, detail=str(exc)) from exc
    except Exception as exc:
        raise HTTPException(
            status_code=503,
            detail="The trained prediction model could not be loaded.",
        ) from exc

    expected_features = list(model.feature_names_in_)
    supplied_features = set(request.features)
    unknown_features = supplied_features.difference(expected_features)

    if unknown_features:
        raise HTTPException(
            status_code=422,
            detail={
                "message": "Unknown feature fields were supplied.",
                "unknown_features": sorted(unknown_features),
            },
        )

    # Missing fields are passed as null so the fitted imputers can handle them.
    row = {
        feature: request.features.get(feature)
        for feature in expected_features
    }
    input_frame = pd.DataFrame([row], columns=expected_features)

    try:
        probability = float(model.predict_proba(input_frame)[0][1])
    except Exception as exc:
        raise HTTPException(
            status_code=422,
            detail=(
                "The supplied feature values could not be processed. "
                "Check numeric fields and categorical values."
            ),
        ) from exc

    predicted_class = int(probability >= request.threshold)

    return {
        "prediction": predicted_class,
        "prediction_label": (
            "readmission_within_30_days"
            if predicted_class == 1
            else "no_readmission_within_30_days"
        ),
        "readmission_probability": round(probability, 6),
        "readmission_probability_percent": round(probability * 100, 2),
        "threshold": request.threshold,
        "model": "logistic_regression",
        "disclaimer": (
            "Research prototype only. This prediction is not a diagnosis "
            "or a clinically validated decision."
        ),
    }
