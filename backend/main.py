from fastapi import FastAPI
# from user.router import user_router
from backend.train import router


app = FastAPI()

@app.get("/health")
def health_check():
    return {"message": "Train Tracking API Running"}


# app.include_router(user_router,prefix='/user')
app.include_router(router.train_router,prefix='/train')