import requests
import json
from datetime import datetime
import pandas as pd
import argparse

# Parse console arguments
parser = argparse.ArgumentParser(description="Fetch and filter matchdays from JSON data.")
parser.add_argument("--URL", type=str, default="https://sgobz.handball-apps.de/get-tables.php?env=json&type=table&leagues=219", help="URL of the JSON data.")
args = parser.parse_args()

response = requests.get(args.URL)
response.raise_for_status()  # Raise error if download fails

data = response.json()

with open("current_standings.json", "a+", encoding="utf-8") as f:
    json.dump(data, f, ensure_ascii=False, indent=2)

df = pd.DataFrame(data)
standings_df = pd.DataFrame(df['standings'].tolist()[0])

with open("standings.tex", "w", encoding="utf-8") as f:    
    standings_df['sPsM'] = standings_df['sP'] + ":" + standings_df['sM']
    f.write(standings_df[['p', 't', 'w', 'd', 'l', 'sPsM']].to_latex(index=False))