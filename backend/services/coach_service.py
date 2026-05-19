from collections import defaultdict


def generate_daily_advice(
    calories_target: int,
    calories_today: int,
    proteins_today: float,
    carbs_today: float,
    fats_today: float,
    water_today: int
) -> dict:
    messages = []

    if calories_today == 0:
        messages.append("Tu n'as pas encore ajouté de repas aujourd'hui.")
    elif calories_today < calories_target * 0.7:
        messages.append("Tu es encore loin de ton objectif calorique aujourd'hui.")
    elif calories_today <= calories_target:
        messages.append("Tu es dans une bonne zone par rapport à ton objectif calorique.")
    else:
        messages.append("Tu as dépassé ton objectif calorique aujourd'hui. Essaie d'équilibrer le prochain repas.")

    if proteins_today < 60:
        messages.append("Tes protéines sont un peu faibles. Ajoute du poulet, des œufs, du thon ou du yaourt grec.")
    else:
        messages.append("Ton apport en protéines est correct.")

    if water_today < 1500:
        messages.append("Essaie de boire plus d'eau aujourd'hui.")
    else:
        messages.append("Ton hydratation est bonne.")

    score = 0

    if calories_target > 0:
        diff = abs(calories_target - calories_today)
        if diff <= calories_target * 0.1:
            score += 40
        elif diff <= calories_target * 0.25:
            score += 25
        else:
            score += 10

    if proteins_today >= 60:
        score += 25

    if water_today >= 2000:
        score += 20
    elif water_today >= 1500:
        score += 10

    if calories_today > 0:
        score += 15

    return {
        "score": min(score, 100),
        "advice": " ".join(messages)
    }


def analyze_week(calories_target: int, meals: list) -> dict:
    if not meals:
        return {
            "total_calories": 0,
            "average_calories_per_day": 0,
            "total_proteins": 0,
            "total_carbs": 0,
            "total_fats": 0,
            "meals_count": 0,
            "most_caloric_meal": None,
            "message": "Aucun repas enregistré cette semaine."
        }

    total_calories = sum(meal.calories for meal in meals)
    total_proteins = sum(meal.proteins for meal in meals)
    total_carbs = sum(meal.carbs for meal in meals)
    total_fats = sum(meal.fats for meal in meals)

    calories_by_date = defaultdict(int)

    for meal in meals:
        calories_by_date[meal.date] += meal.calories

    average_calories_per_day = total_calories / 7
    most_caloric_meal = max(meals, key=lambda meal: meal.calories)

    if average_calories_per_day < calories_target * 0.8:
        message = "Cette semaine, tu es souvent en dessous de ton objectif calorique."
    elif average_calories_per_day <= calories_target * 1.1:
        message = "Bonne semaine ! Ton apport calorique est proche de ton objectif."
    else:
        message = "Cette semaine, tu as souvent dépassé ton objectif calorique."

    return {
        "total_calories": total_calories,
        "average_calories_per_day": round(average_calories_per_day, 1),
        "total_proteins": round(total_proteins, 1),
        "total_carbs": round(total_carbs, 1),
        "total_fats": round(total_fats, 1),
        "meals_count": len(meals),
        "most_caloric_meal": {
            "name": most_caloric_meal.name,
            "calories": most_caloric_meal.calories
        },
        "message": message
    }