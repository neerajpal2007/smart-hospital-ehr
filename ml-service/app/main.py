from fastapi import FastAPI

app = FastAPI(
    title="Smart Hospital ML Service",
    description="Machine learning service for patient risk prediction",
    version="1.0.0",
)


@app.get("/health")
def health_check():
    return {
        "status": "UP",
        "service": "smart-hospital-ml-service",
        "message": "ML service is running",
    }


@app.get("/")
def root():
    return {
        "message": "Smart Hospital Patient Risk Prediction API",
    }
