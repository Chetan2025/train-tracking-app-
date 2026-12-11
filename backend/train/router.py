from fastapi import APIRouter
from . import controller, schemas

train_router = APIRouter()

@train_router.post('/')
def train_live(train_body: schemas.QuerySchema ):
    return controller.live_location(train_body)