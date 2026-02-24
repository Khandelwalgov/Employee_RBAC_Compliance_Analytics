import pandas as pd
import numpy as np

def generate_complex_dataset(n_samples=10000):
    np.random.seed(42)
    avg_hrs_6m = np.random.normal(8, 0.5, n_samples)
    avg_hrs_30d = avg_hrs_6m + np.random.normal(0.5, 1, n_samples)
    avg_hrs_15d = avg_hrs_30d + np.random.normal(0.5, 1.5, n_samples)
    avg_hrs_7d = avg_hrs_15d + np.random.normal(1, 2, n_samples)
    weekend_hrs_27w = np.random.uniform(0, 4, n_samples)
    weekend_hrs_5w = weekend_hrs_27w + np.random.uniform(0, 4, n_samples)
    weekend_hrs_2w = weekend_hrs_5w + np.random.uniform(0, 4, n_samples)
    weekend_hrs_curr = np.random.uniform(0, 12, n_samples)
    consecutive_10hr_days = np.random.randint(0, 8, n_samples)

    data = pd.DataFrame({
        'avg_hrs_7d': avg_hrs_7d.clip(4, 16),
        'avg_hrs_15d': avg_hrs_15d.clip(4, 15),
        'avg_hrs_30d': avg_hrs_30d.clip(5, 14),
        'avg_hrs_6m': avg_hrs_6m.clip(6, 12),
        'weekend_hrs_curr': weekend_hrs_curr,
        'weekend_hrs_2w': weekend_hrs_2w.clip(0, 16),
        'weekend_hrs_5w': weekend_hrs_5w.clip(0, 16),
        'weekend_hrs_27w': weekend_hrs_27w,
        'consecutive_10hr_days': consecutive_10hr_days
    })

    # 🧠 Complex Risk Score Logic (0.0 to 1.0)
    # High recent hours + High weekend hours + No rest = High Burnout
    recent_stress = (data['avg_hrs_7d'] * 0.35) + (data['consecutive_10hr_days'] * 1.5)
    weekend_stress = (data['weekend_hrs_curr'] * 0.25) + (data['weekend_hrs_2w'] * 0.15)
    long_term_fatigue = (data['avg_hrs_6m'] * 0.1)
    
    # Interaction effect: stress hits harder if long-term fatigue is already high
    raw_score = recent_stress + weekend_stress + (recent_stress * long_term_fatigue * 0.05)
    
    # Normalize to 0-1 scale
    data['risk_score'] = (raw_score - raw_score.min()) / (raw_score.max() - raw_score.min())
    
    # Add a bit of random noise to prevent the model from being 100% perfect (realism)
    data['risk_score'] += np.random.normal(0, 0.02, n_samples)
    data['risk_score'] = data['risk_score'].clip(0, 1)

    data.to_csv("burnout_data.csv", index=False)
    print(f"Successfully generated {n_samples} data points in burnout_data.csv")

if __name__ == "__main__":
    generate_complex_dataset()