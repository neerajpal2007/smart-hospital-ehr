
from pathlib import Path
import json

import joblib
import numpy as np
import pandas as pd

from sklearn.compose import ColumnTransformer
from sklearn.dummy import DummyClassifier
from sklearn.impute import SimpleImputer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (
    accuracy_score,
    average_precision_score,
    classification_report,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
    roc_auc_score,
)
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import OneHotEncoder, StandardScaler


BASE_DIR = Path(__file__).resolve().parents[1]
DATA_DIR = BASE_DIR / "datasets"
MODEL_DIR = BASE_DIR / "models"

TRAIN_FILE = DATA_DIR / "train.csv"
TEST_FILE = DATA_DIR / "test.csv"

MODEL_FILE = MODEL_DIR / "readmission_pipeline.joblib"
METRICS_FILE = MODEL_DIR / "evaluation_metrics.json"

TARGET = "readmitted"

# These are categorical variables even when stored as numbers.
CATEGORICAL_COLUMNS = [
    "race",
    "gender",
    "age",
    "weight",
    "payer_code",
    "medical_specialty",
    "diag_1",
    "diag_2",
    "diag_3",
    "admission_type_id",
    "discharge_disposition_id",
    "admission_source_id",
    "max_glu_serum",
    "A1Cresult",
    "metformin",
    "repaglinide",
    "nateglinide",
    "chlorpropamide",
    "glimepiride",
    "acetohexamide",
    "glipizide",
    "glyburide",
    "tolbutamide",
    "pioglitazone",
    "rosiglitazone",
    "acarbose",
    "miglitol",
    "troglitazone",
    "tolazamide",
    "examide",
    "citoglipton",
    "insulin",
    "glyburide-metformin",
    "glipizide-metformin",
    "glimepiride-pioglitazone",
    "metformin-rosiglitazone",
    "metformin-pioglitazone",
    "change",
    "diabetesMed",
]


def load_data():
    if not TRAIN_FILE.exists() or not TEST_FILE.exists():
        raise FileNotFoundError(
            "Training/test files not found. "
            "Run: python -m scripts.prepare_dataset"
        )

    train_df = pd.read_csv(TRAIN_FILE)
    test_df = pd.read_csv(TEST_FILE)

    if TARGET not in train_df or TARGET not in test_df:
        raise ValueError(f"Target column '{TARGET}' is missing.")

    X_train = train_df.drop(columns=[TARGET])
    y_train = train_df[TARGET].astype(int)

    X_test = test_df.drop(columns=[TARGET])
    y_test = test_df[TARGET].astype(int)

    if set(X_train.columns) != set(X_test.columns):
        raise ValueError("Training and testing feature columns do not match.")

    X_test = X_test[X_train.columns]

    return X_train, X_test, y_train, y_test


def build_pipeline(X: pd.DataFrame) -> Pipeline:
    categorical = [
        column
        for column in CATEGORICAL_COLUMNS
        if column in X.columns
    ]

    numeric = [
        column
        for column in X.columns
        if column not in categorical
    ]

    # Force coded categorical fields to strings.
    X = X.copy()
    for column in categorical:
        X[column] = X[column].astype("string")

    numeric_pipeline = Pipeline(
        steps=[
            ("imputer", SimpleImputer(strategy="median")),
            ("scaler", StandardScaler()),
        ]
    )

    categorical_pipeline = Pipeline(
        steps=[
            (
                "imputer",
                SimpleImputer(
                    strategy="constant",
                    fill_value="Missing",
                ),
            ),
            (
                "encoder",
                OneHotEncoder(
                    handle_unknown="ignore",
                    min_frequency=10,
                ),
            ),
        ]
    )

    preprocessor = ColumnTransformer(
        transformers=[
            ("numeric", numeric_pipeline, numeric),
            ("categorical", categorical_pipeline, categorical),
        ],
        remainder="drop",
    )

    classifier = LogisticRegression(
        max_iter=1000,
        class_weight="balanced",
        solver="liblinear",
        random_state=42,
    )

    return Pipeline(
        steps=[
            ("preprocessor", preprocessor),
            ("classifier", classifier),
        ]
    )


def evaluate_model(model, X_test, y_test):
    probabilities = model.predict_proba(X_test)[:, 1]
    predictions = (probabilities >= 0.5).astype(int)

    return {
        "threshold": 0.5,
        "accuracy": float(accuracy_score(y_test, predictions)),
        "precision": float(precision_score(
            y_test, predictions, zero_division=0
        )),
        "recall": float(recall_score(
            y_test, predictions, zero_division=0
        )),
        "f1_score": float(f1_score(
            y_test, predictions, zero_division=0
        )),
        "roc_auc": float(roc_auc_score(y_test, probabilities)),
        "pr_auc": float(average_precision_score(
            y_test, probabilities
        )),
        "confusion_matrix": confusion_matrix(
            y_test, predictions
        ).tolist(),
        "classification_report": classification_report(
            y_test,
            predictions,
            output_dict=True,
            zero_division=0,
        ),
    }


def main():
    MODEL_DIR.mkdir(parents=True, exist_ok=True)

    X_train, X_test, y_train, y_test = load_data()

    print("Training dataset:", X_train.shape)
    print("Testing dataset:", X_test.shape)
    print("\nTraining target distribution:")
    print(y_train.value_counts(normalize=True))

    # Majority-class baseline.
    baseline = DummyClassifier(strategy="most_frequent")
    baseline.fit(X_train, y_train)
    baseline_predictions = baseline.predict(X_test)

    baseline_metrics = {
        "accuracy": float(
            accuracy_score(y_test, baseline_predictions)
        ),
        "precision": float(
            precision_score(
                y_test, baseline_predictions, zero_division=0
            )
        ),
        "recall": float(
            recall_score(
                y_test, baseline_predictions, zero_division=0
            )
        ),
        "f1_score": float(
            f1_score(
                y_test, baseline_predictions, zero_division=0
            )
        ),
    }

    print("\nTraining Logistic Regression...")
    model = build_pipeline(X_train)
    model.fit(X_train, y_train)

    print("Evaluating on held-out test data...")
    model_metrics = evaluate_model(model, X_test, y_test)

    results = {
        "project": "Smart Hospital Patient Risk Prediction",
        "dataset": "UCI Diabetes 130-US Hospitals (ID 296)",
        "prediction_target": "Readmission within 30 days",
        "prediction_point": "Hospital discharge",
        "positive_class": 1,
        "negative_class": 0,
        "training_rows": int(len(X_train)),
        "testing_rows": int(len(X_test)),
        "positive_class_rate_test": float(y_test.mean()),
        "baseline": baseline_metrics,
        "logistic_regression": model_metrics,
        "limitations": [
            "Historical US diabetes cohort from 1999-2008.",
            "Research prototype, not clinically validated.",
            "Performance may not generalize to other hospitals or populations.",
            "Threshold 0.5 is a default, not a clinically optimized threshold.",
        ],
    }

    joblib.dump(model, MODEL_FILE)

    with open(METRICS_FILE, "w", encoding="utf-8") as file:
        json.dump(results, file, indent=4)

    print("\nMODEL EVALUATION")
    print("----------------")
    print(json.dumps(model_metrics, indent=4))

    print("\nBASELINE")
    print("--------")
    print(json.dumps(baseline_metrics, indent=4))

    print(f"\nSaved model: {MODEL_FILE}")
    print(f"Saved metrics: {METRICS_FILE}")
    print("\nTraining and evaluation completed.")


if __name__ == "__main__":
    main()
