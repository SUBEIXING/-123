"""
Exercise Video Fetcher - 使用 Pexels API 获取真实训练视频

使用方法:
1. 在 https://www.pexels.com/api/ 免费注册获取 API Key
2. 设置环境变量: export PEXELS_API_KEY=你的key
3. 运行: python fetch_exercise_videos.py
"""

import os
import sys
import json
import urllib.request
import urllib.parse
import ssl
import time

PEXELS_API_KEY = os.environ.get("PEXELS_API_KEY", "")
MYSQL_HOST = "localhost"
MYSQL_PORT = 3306
MYSQL_USER = "root"
MYSQL_PASSWORD = "root"
MYSQL_DB = "gym"
BASE_API = "https://api.pexels.com/videos/search"

# 要搜索的练习动作
EXERCISES = [
    {"name": "深蹲", "muscles": "腿部", "query": "squat exercise gym"},
    {"name": "卧推", "muscles": "胸肌", "query": "bench press exercise gym"},
    {"name": "硬拉", "muscles": "背肌", "query": "deadlift exercise gym"},
    {"name": "引体向上", "muscles": "背肌", "query": "pull up exercise gym"},
    {"name": "俯卧撑", "muscles": "胸肌", "query": "push up exercise"},
    {"name": "肩推", "muscles": "肩部", "query": "shoulder press exercise gym"},
    {"name": "二头弯举", "muscles": "手臂", "query": "bicep curl exercise gym"},
    {"name": "三头下压", "muscles": "手臂", "query": "tricep pushdown exercise gym"},
    {"name": "卷腹", "muscles": "核心", "query": "crunch abdominal exercise"},
    {"name": "平板支撑", "muscles": "核心", "query": "plank exercise fitness"},
    {"name": "臀桥", "muscles": "腿部", "query": "glute bridge exercise"},
    {"name": "箭步蹲", "muscles": "腿部", "query": "lunge exercise gym"},
    {"name": "侧平举", "muscles": "肩部", "query": "lateral raise exercise gym"},
    {"name": "高位下拉", "muscles": "背肌", "query": "lat pulldown exercise gym"},
    {"name": "划船", "muscles": "背肌", "query": "barbell row exercise gym"},
]

DIFFICULTIES = ["初级", "中级", "高级"]


def search_videos(query, per_page=5):
    """调用 Pexels API 搜索视频"""
    params = urllib.parse.urlencode({
        "query": query,
        "per_page": per_page,
        "size": "medium",
        "orientation": "landscape"
    })
    url = f"{BASE_API}?{params}"

    req = urllib.request.Request(url)
    req.add_header("Authorization", PEXELS_API_KEY)

    ctx = ssl.create_default_context()
    try:
        with urllib.request.urlopen(req, context=ctx, timeout=30) as resp:
            data = json.loads(resp.read().decode())
        return data.get("videos", [])
    except Exception as e:
        print(f"  API 请求失败: {e}")
        return []


def get_best_video_url(video):
    """获取最适合的视频 URL（优先 HD）"""
    files = video.get("video_files", [])
    # 优先 HD (1920x1080), 其次 SD (960x540), 最后取第一个
    hd = [f for f in files if f.get("width") == 1920]
    if hd:
        return hd[0]["link"]
    sd = [f for f in files if f.get("width") == 960]
    if sd:
        return sd[0]["link"]
    return files[0]["link"] if files else ""


def fetch_all_videos():
    """获取所有练习视频"""
    all_videos = []

    for ex in EXERCISES:
        print(f"搜索: {ex['name']} ({ex['query']})...")
        videos = search_videos(ex["query"], per_page=3)
        time.sleep(1)  # 避免频率限制

        for v in videos:
            url = get_best_video_url(v)
            if not url:
                continue
            difficulty = DIFFICULTIES[len(all_videos) % 3]
            all_videos.append({
                "exercise_name": ex["name"],
                "video_title": f"{ex['name']} - {difficulty}训练",
                "description": f"这是一个{difficulty}级别的{ex['name']}训练视频，主要针对{ex['muscles']}进行训练。",
                "difficulty_level": difficulty,
                "target_muscles": ex["muscles"],
                "duration": v.get("duration", 60),
                "video_url": url,
                "pexels_id": v.get("id"),
                "photographer": v.get("user", {}).get("name", ""),
            })
            print(f"  ✓ {all_videos[-1]['video_title']}")

    return all_videos


def generate_sql(videos):
    """生成 SQL INSERT 语句"""
    lines = []
    lines.append("-- 从 Pexels API 获取的真实训练视频")
    lines.append("-- 来源: Pexels.com (免费使用，无需署名)")
    lines.append("-- 摄影师致谢:")
    seen = set()
    for v in videos:
        p = v.get("photographer", "")
        if p and p not in seen:
            seen.add(p)
            lines.append(f"--   {p}")
    lines.append("")
    lines.append("DELETE FROM exercise_video WHERE video_url LIKE '%pexels%';")
    lines.append("")

    for v in videos:
        url = v["video_url"].replace("'", "''")
        desc = v["description"].replace("'", "''")
        title = v["video_title"].replace("'", "''")
        name = v["exercise_name"].replace("'", "''")
        muscles = v["target_muscles"].replace("'", "''")
        diff = v["difficulty_level"].replace("'", "''")

        sql = (
            f"INSERT INTO exercise_video "
            f"(exercise_name, video_title, description, difficulty_level, "
            f"target_muscles, duration, view_count, like_count, video_url, create_time, update_time) "
            f"VALUES ('{name}', '{title}', '{desc}', '{diff}', "
            f"'{muscles}', {v['duration']}, 0, 0, '{url}', NOW(), NOW());"
        )
        lines.append(sql)

    return "\n".join(lines)


def main():
    if not PEXELS_API_KEY:
        print("=" * 60)
        print("  需要 Pexels API Key")
        print("=" * 60)
        print()
        print("获取步骤:")
        print("  1. 打开 https://www.pexels.com/api/")
        print("  2. 点击 'Sign up for free' 注册")
        print("  3. 复制你的 API Key")
        print("  4. 运行: PEXELS_API_KEY=你的key python fetch_exercise_videos.py")
        print()
        print("Pexels API 完全免费: 200次请求/小时, 20000次/月")
        sys.exit(0)

    print("=" * 60)
    print("  健身视频获取工具 - Pexels API")
    print("=" * 60)
    print()

    videos = fetch_all_videos()
    print()
    print(f"共获取 {len(videos)} 个视频")

    if not videos:
        print("未获取到视频，请检查网络或API Key")
        sys.exit(1)

    # 生成 SQL 文件
    sql = generate_sql(videos)
    sql_file = "exercise_videos_pexels.sql"
    with open(sql_file, "w", encoding="utf-8") as f:
        f.write(sql)
    print(f"SQL 文件已生成: {sql_file}")

    # 生成 JSON 文件（备用）
    json_file = "exercise_videos_pexels.json"
    with open(json_file, "w", encoding="utf-8") as f:
        json.dump(videos, f, ensure_ascii=False, indent=2)
    print(f"JSON 文件已生成: {json_file}")

    print()
    print("导入方式:")
    print(f"  mysql -u{MYSQL_USER} -p{MYSQL_PASSWORD} {MYSQL_DB} < {sql_file}")
    print()
    print("或直接使用生成的 JSON + SQL 文件手动导入。")


if __name__ == "__main__":
    main()