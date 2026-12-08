from pathlib import Path

import pandas as pd
from ucimlrepo import fetch_ucirepo

DATA_DIR = Path(__file__).resolve().parents[1] / "datasets"
OUTPUT_FILE = DATA_DIR / "diabetes_130_raw.csv"


def main() -> None:
    DATA_DIR.mkdir(parents=True, exist_ok=True)

    print("Downloading UCI Diabetes 130-US Hospitals dataset (ID 296)...")
    dataset = fetch_ucirepo(id=296)

    features = dataset.data.features
    targets = dataset.data.targets

    if features is None or targets is None:
        raise RuntimeError("UCI dataset did not return both features and targets.")

    df = pd.concat(
        [features.reset_index(drop=True), targets.reset_index(drop=True)],
        axis=1,
    )

    if "readmitted" not in df.columns:
        raise ValueError("Expected 'readmitted' target column was not found.")

    df.to_csv(OUTPUT_FILE, index=False)

    print(f"Saved: {OUTPUT_FILE}")
    print(f"Rows: {len(df)}")
    print(f"Columns: {len(df.columns)}")
    print("\nReadmission label distribution:")
    print(df["readmitted"].value_counts(dropna=False))


if __name__ == "__main__":
    main()
