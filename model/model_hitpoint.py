from flask import Flask, request, jsonify
import joblib
import pandas as pd
import numpy as np

app = Flask(__name__)
model_data = joblib.load("burnout_xgb_model.pkl")
model = model_data['model']
required_features = model_data['features']

@app.route('/predict', methods=['POST'])
def predict():
    try:
        data = request.get_json()
        if not data:
            return jsonify({"error": "No data provided"}), 400
        input_df = pd.DataFrame([data])
        missing = [f for f in required_features if f not in input_df.columns]
        if missing:
            return jsonify({"error": f"Missing features: {missing}"}), 400
        input_df = input_df[required_features]
        prediction = model.predict(input_df)
        risk_score = float(prediction[0])
        return jsonify({
            "risk_score": round(risk_score, 4),
            "status": "success",
            "recommendation": "High Risk" if risk_score > 0.7 else "Moderate" if risk_score > 0.4 else "Healthy"
        })
    except Exception as e:
        return jsonify({"error": str(e)}), 500

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)