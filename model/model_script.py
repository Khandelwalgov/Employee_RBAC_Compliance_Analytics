import pandas as pd
import xgboost as xgb
import joblib
from sklearn.model_selection import train_test_split
from sklearn.metrics import mean_squared_error, r2_score

def train_burnout_model():
    df = pd.read_csv("burnout_data.csv")
    X = df.drop('risk_score', axis=1)
    y = df['risk_score']
    X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
    model = xgb.XGBRegressor(
        n_estimators=200,
        learning_rate=0.05,
        max_depth=8,
        subsample=0.8,
        colsample_bytree=0.8,
        n_jobs=-1,
        random_state=42
    )
    print("Training XGBoost model...")
    model.fit(X_train, y_train)
    predictions = model.predict(X_test)
    rmse = np.sqrt(mean_squared_error(y_test, predictions))
    r2 = r2_score(y_test, predictions)
    
    print(f"Model trained. R2 Score: {r2:.4f}, RMSE: {rmse:.4f}")
    model_data = {
        'model': model,
        'features': list(X.columns)
    }
    joblib.dump(model_data, "burnout_xgb_model.pkl")
    print("Model exported to burnout_xgb_model.pkl")

if __name__ == "__main__":
    import numpy as np # Needed for RMSE calculation
    train_burnout_model()