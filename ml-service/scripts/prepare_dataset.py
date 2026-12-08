from pathlib import Path

import pandas as pd
from sklearn.model_selection import GroupShuffleSplit

DATA_DIR = Path(__file__).resolve().parents[1] / "datasets"
RAW_FILE = DATA_DIR / "diabetes_130_raw.csv"
TRAIN_FILE = DATA_DIR / "train.csv"
TEST_FILE = DATA_DIR / "test.csv"

TARGET = "readmitted"
GROUP = "patient_nbr"

# Identifiers are never used as model features.
DROP_COLUMNS = ["encounter_id", "patient_nbr", TARGET]

TARGET_MAPPING = {
    "<30": 1,  # Readmitted within 30 days
    ">30": 0,  # Readmitted after 30 days
    "NO": 0,   # No readmission recorded
}


def main() -> None:
    if not RAW_FILE.exists():
        raise FileNotFoundError(
            f"{RAW_FILE} not found. Run: python -m scripts.download_dataset"
        )

    df = pd.read_csv(RAW_FILE, keep_default_na=False)
    required = {TARGET, GROUP}
    missing = required.difference(df.columns)
    if missing:
        raise ValueError(f"Missing required columns: {sorted(missing)}")

    # UCI uses '?' for missing values in several columns.
    df = df.replace(["?", ""], pd.NA)
    df[TARGET] = df[TARGET].map(TARGET_MAPPING)

    # Exclude records without a usable outcome or patient grouping key.
    df = df.dropna(subset=[TARGET, GROUP]).copy()
    df[TARGET] = df[TARGET].astype("int64")

    feature_columns = [c for c in df.columns if c not in DROP_COLUMNS]
    X = df[feature_columns]
    y = df[TARGET]
    groups = df[GROUP]

    # Group by patient so a patient's encounters cannot cross the split.
    splitter = GroupShuffleSplit(
        n_splits=1,
        test_size=0.20,
        random_state=42,
    )
    train_idx, test_idx = next(splitter.split(X, y, groups=groups))

    train_df = X.iloc[train_idx].copy()
    train_df[TARGET] = y.iloc[train_idx].to_numpy()

    test_df = X.iloc[test_idx].copy()
    test_df[TARGET] = y.iloc[test_idx].to_numpy()

    DATA_DIR.mkdir(parents=True, exist_ok=True)
    train_df.to_csv(TRAIN_FILE, index=False)
    test_df.to_csv(TEST_FILE, index=False)

    train_patients = set(groups.iloc[train_idx].astype(str))
    test_patients = set(groups.iloc[test_idx].astype(str))
    overlap = train_patients.intersection(test_patients)
    if overlap:
        raise RuntimeError("Patient leakage detected between train and test.")

    print("Dataset preparation completed.")
    print(f"Training rows: {len(train_df)}")
    print(f"Testing rows: {len(test_df)}")
    print(f"Unique training patients: {len(train_patients)}")
    print(f"Unique testing patients: {len(test_patients)}")
    print(f"Patient overlap: {len(overlap)}")
    print("\nTraining target distribution:")
    print(train_df[TARGET].value_counts(normalize=True).sort_index())
    print("\nTesting target distribution:")
    print(test_df[TARGET].value_counts(normalize=True).sort_index())
    print(f"\nTraining file: {TRAIN_FILE}")
    print(f"Testing file: {TEST_FILE}")


if __name__ == "__main__":
    main()
