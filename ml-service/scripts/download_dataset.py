from pathlib import Path

import pandas as pd
from ucimlrepo import fetch_ucirepo

DATA_DIR = Path(__file__).resolve().parents[1] / "datasets"
OUTPUT_FILE = DATA_DIR / "diabetes_130_raw.csv"


def main() -> None:
    DATA_DIR.mkdir(parents=True, exist_ok=True)

    print("Downloading UCI Diabetes 130-US Hospitals dataset (ID 296)...")
    dataset = fetch_ucirepo(id=296)

    ids = dataset.data.ids
    features = dataset.data.features
    targets = dataset.data.targets

    if ids is None or features is None or targets is None:
        raise RuntimeError(
            "UCI dataset must provide ID, feature, and target dataframes."
        )

    # UCI exposes encounter_id and patient_nbr separately as ID columns.
    # Retain them in the raw file for traceability and patient-level splitting.
    df = pd.concat(
        [
            ids.reset_index(drop=True),
            features.reset_index(drop=True),
            targets.reset_index(drop=True),
        ],
        axis=1,
    )

    required_columns = {"encounter_id", "patient_nbr", "readmitted"}
    missing = required_columns.difference(df.columns)
    if missing:
        raise ValueError(
            f"UCI dataset is missing expected columns: {sorted(missing)}. "
            f"Returned columns: {df.columns.tolist()}"
        )

    df.to_csv(OUTPUT_FILE, index=False)

    print(f"Saved: {OUTPUT_FILE}")
    print(f"Rows: {len(df)}")
    print(f"Columns: {len(df.columns)}")
    print(f"ID columns: {ids.columns.tolist()}")
    print("\nReadmission label distribution:")
    print(df["readmitted"].value_counts(dropna=False))


if __name__ == "__main__":
    main()
