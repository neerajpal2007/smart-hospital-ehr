import numpy as np
from fastapi.testclient import TestClient

from app import main


client = TestClient(main.app)


class FakeModel:
    feature_names_in_ = np.array(["feature_a", "feature_b"])

    def predict_proba(self, frame):
        assert list(frame.columns) == ["feature_a", "feature_b"]
        return np.array([[0.25, 0.75]])


def test_health_endpoint():
    response = client.get("/health")

    assert response.status_code == 200
    assert response.json()["status"] == "UP"


def test_prediction_endpoint(monkeypatch):
    monkeypatch.setattr(main, "load_model", lambda: FakeModel())

    response = client.post(
        "/predict",
        json={
            "features": {"feature_a": 12},
            "threshold": 0.5,
        },
    )

    assert response.status_code == 200
    body = response.json()
    assert body["prediction"] == 1
    assert body["readmission_probability"] == 0.75
    assert body["readmission_probability_percent"] == 75.0


def test_prediction_rejects_unknown_features(monkeypatch):
    monkeypatch.setattr(main, "load_model", lambda: FakeModel())

    response = client.post(
        "/predict",
        json={"features": {"unknown_feature": 123}},
    )

    assert response.status_code == 422
