from fastapi import APIRouter

user_router = APIRouter()

@user_router.get('/login')
def login_user():
    return {"login page"}