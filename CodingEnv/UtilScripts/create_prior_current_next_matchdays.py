import requests
import json
from datetime import datetime
import pandas as pd
import argparse

# Parse console arguments
parser = argparse.ArgumentParser(description="Fetch and filter matchdays from JSON data.")
parser.add_argument("--URL", type=str, default="https://sgobz.handball-apps.de/get-tables.php?env=json&type=allgames&leagues=219", help="URL of the JSON data.")
parser.add_argument("--days-before", type=int, default=14, help="Number of days before today to include.")
parser.add_argument("--days-after", type=int, default=14, help="Number of days after today to include.")
args = parser.parse_args()

response = requests.get(args.URL)
response.raise_for_status()  # Raise error if download fails

data = response.json()

with open("current_matchdays.json", "w", encoding="utf-8") as f:
    json.dump(data, f, ensure_ascii=False, indent=2)

df = pd.DataFrame(data)

# Convert date column to datetime
df['d'] = pd.to_datetime(df['d'], format='%d.%m.%Y')

# Filter data based on today's date
today = pd.Timestamp(datetime.now().date())
start_date = today - pd.Timedelta(days=args.days_before)
end_date = today + pd.Timedelta(days=args.days_after)
filtered_df = df.query("d >= @start_date and d <= @end_date").sort_values(by='d')

# Write filtered data to a LaTeX table
with open("filtered_matchdays.tex", "a+", encoding="utf-8") as f:
    # Convert date back to the desired format
    filtered_df['d'] = filtered_df['d'].dt.strftime('%d-%m-%Y')
    f.write(filtered_df[['d', 'tH', 'tG', 'sH', 'sG']].to_latex())

#TODO Highlight rows with "Südpfalz Tiger"
with open("filtered_matchdays.tex", "a+", encoding="utf-8") as f:
    lines = f.readlines()
    for row in lines:
        print(row)
        if row.find("Südpfalz Tiger") != -1:
            row = "\\RowStyle{\\bfseries}" + row
        f.write(row)