from backend.utils import settings
import http.client
import json
from datetime import datetime
from . import schemas

def live_location(train_body: schemas.QuerySchema):

    data = train_body.model_dump()
    departure_date = datetime.now().strftime("%Y%m%d")

    conn = http.client.HTTPSConnection(settings.TRAIN_HOST)

    headers = {
        "x-rapidapi-key": settings.TRAIN_API_KEY,
        "x-rapidapi-host": settings.TRAIN_HOST,
    }

    print(data["train_no"])

    url = (
        f"/api/trains/v1/train/status?"
        f"departure_date={departure_date}"
        f"&isH5=true"
        f"&client=web"
        f"&deviceIdentifier=Mozilla%20Firefox-138.0.0.0"
        f"&train_number={data['train_no']}"
    )

    conn.request("GET", url, headers=headers)

    res = conn.getresponse()
    response_data = res.read()

    result_json = json.loads(response_data.decode("utf-8"))

    # split result_json
    body = result_json.get("body", {})
    status = result_json.get("status", {})


    if status.get("result") != "success":
        error_message = status.get("message", {}).get(
            "message", "Something went wrong."
        )

        return error_message

    train_data = {
        "train_no": data["train_no"],
        "current_station": body.get("current_station"),
        "terminated": body.get("terminated"),
        "train_status_message": body.get("train_status_message")
    }

    stations = body.get("stations", [])

    return {
        "train_data": train_data,
        "stations": stations
    }