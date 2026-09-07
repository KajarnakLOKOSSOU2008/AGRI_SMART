# AGRI_SMART

> ML-powered agricultural decision support for Africa.

Smart agriculture platform — crop recommendation, yield prediction, and climate-aware planning for African farmers.

![AGRI_SMART](https://kajarnaklokossou2008.github.io/AGRI_SMART/)

## ✨ Features

- **Crop Recommendation** — Suggests the best crop for a plot based on soil N-P-K, pH, rainfall, temperature and historical yield data.
- **Yield Prediction** — Forecast expected yield (kg/ha) per crop with confidence intervals, calibrated to local agro-ecological zones.
- **Climate-aware Planning** — Integrates seasonal forecasts to recommend sowing windows, irrigation schedules and drought-resilient varieties.
- **Soil Analysis** — Accepts lab results or farmer-estimated inputs and produces actionable fertiliser and amendment recommendations.
- **Weather Integration** — Pulls current and forecasted weather from OpenWeather & open meteo APIs for any coordinates in Africa.
- **Farmer Dashboard** — Mobile-first React dashboard — manage plots, view recommendations, and log actual harvests for model feedback.

## 🛠 Tech Stack

- `Python`
- `scikit-learn`
- `FastAPI`
- `React`
- `Pandas`

## 🚀 Quickstart

```bash
git clone https://github.com/KajarnakLOKOSSOU2008/AGRI_SMART.git
cd AGRI_SMART
# see repo README for install / run instructions
```

## 🏗 Architecture

The codebase is structured around small, swappable modules — every concern
(input, processing, output) lives behind a tiny interface so that
implementations can be replaced without touching call sites.

## 🔗 Links

- **GitHub:** https://github.com/KajarnakLOKOSSOU2008/AGRI_SMART
- **Landing page:** https://kajarnaklokossou2008.github.io/AGRI_SMART/
- **Author:** Lokossou Dossou Kajarnak · [Kajarnak Tech](https://github.com/KajarnakLOKOSSOU2008)

## 📄 License

MIT © 2026 Kajarnak Tech
