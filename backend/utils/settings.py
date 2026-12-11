from dotenv import load_dotenv
import os 


load_dotenv()

TRAIN_API_KEY = os.getenv("RAPIDAPI_KEY")
TRAIN_HOST = os.getenv("RAPIDAPI_HOST")