# pip install fastapi "uvicorn[standard]" yake
# # 如果您的博客內容包含 Markdown，也請安裝
# pip install markdown beautifulsoup4

from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
from typing import List
from datetime import datetime
from collections import defaultdict
import yake


# --- Pydantic 模型定義 ---
# 這個模型需要精確匹配從 Spring Boot 發送過來的 JSON 結構

class BlogHistory(BaseModel):
    """
    對應 Spring Boot 中的 BlogHistory DTO。
    Pydantic 會自動處理 JSON 到 Python 對象的轉換和數據驗證。
    """
    userId: int
    blogId: int
    title: str
    content: str
    # FastAPI/Pydantic 會自動將 ISO 格式的日期字符串轉換為 Python 的 datetime 對象
    createdAt: datetime

    # Pydantic v2 中，使用 Field 來為 JSON 鍵指定不同的 Python 變數名
    # 但通常建議保持一致，此處為示範
    # user_id: int = Field(alias="userId")
    # blog_id: int = Field(alias="blogId")


class KeywordResponse(BaseModel):
    """
    定義返回給 Spring Boot 的數據結構。
    """
    keyword: str
    score: float


# --- 初始化 FastAPI 應用和 YAKE! ---
app = FastAPI(
    title="個人化博客推薦 API",
    description="根據用戶的瀏覽歷史記錄，提供加權關鍵詞推薦。",
    version="1.0.0"
)

# YAKE! 提取器可以作為一個全局實例，避免重複創建
kw_extractor = yake.KeywordExtractor(lan="zh", n=3, top=10, features=None)


# --- API 端點 ---
@app.post("/recommend", response_model=List[KeywordResponse])
async def create_recommendations(history_list: List[BlogHistory]):
    """
    接收一個 BlogHistory 對象的列表，並返回推薦的關鍵詞列表。
    列表應按時間倒序排列（最新的記錄在最前面）。
    """
    num_history = len(history_list)

    if num_history == 0:
        return []  # 如果歷史記錄為空，返回空列表

    if num_history > 10:
        raise HTTPException(
            status_code=400,  # Bad Request
            detail="輸入的歷史記錄不能超過10條。"
        )

    # 1. 定義時間權重 (邏輯不變)
    # 假設 history_list 已按時間倒序排列
    time_weights = [1.0 - 0.9 * (i / (num_history - 1)) for i in range(num_history)] if num_history > 1 else [1.0]

    # 2. 匯總關鍵詞 (邏輯不變，但數據源改變)
    aggregated_keywords = defaultdict(float)

    for i, history_item in enumerate(history_list):
        # 數據直接來自請求體，不再需要查詢數據庫
        # 標題是內容的精華，給予更高權重
        text_to_analyze = (history_item.title + ' ') * 3 + history_item.content

        # 獲取時間權重
        current_weight = time_weights[i]

        # 提取關鍵詞
        keywords = kw_extractor.extract_keywords(text_to_analyze)

        # 加權與匯總
        for kw, score in keywords:
            importance = 1 - score  # YAKE! 分數越小越好，轉換為越大越好
            weighted_score = importance * current_weight
            aggregated_keywords[kw] += weighted_score

    # 3. 排序並格式化輸出
    sorted_keywords = sorted(aggregated_keywords.items(), key=lambda item: item[1], reverse=True)

    response_data = [KeywordResponse(keyword=kw, score=s) for kw, s in sorted_keywords[:10]]  # 返回前10個

    return response_data


@app.get("/health")
def health_check():
    return {"status": "ok", "message": "Recommendation service is running."}