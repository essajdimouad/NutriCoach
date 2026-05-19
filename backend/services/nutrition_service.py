def calculate_bmi(weight: float, height_cm: float) -> dict:
    height_m = height_cm / 100
    bmi = weight / (height_m * height_m)

    if bmi < 18.5:
        category = "Insuffisance pondérale"
    elif bmi < 25:
        category = "Normal"
    elif bmi < 30:
        category = "Surpoids"
    else:
        category = "Obésité"

    return {
        "bmi": round(bmi, 2),
        "category": category
    }


def calculate_daily_calories(
    weight: float,
    height_cm: float,
    age: int,
    goal: str,
    activity_level: str
) -> int:
    base = 10 * weight + 6.25 * height_cm - 5 * age + 5

    activity_multiplier = {
        "Faible": 1.2,
        "Moyen": 1.55,
        "Élevé": 1.75
    }.get(activity_level, 1.2)

    goal_adjustment = {
        "Perte de poids": -300,
        "Maintien": 0,
        "Prise de masse": 300
    }.get(goal, 0)

    return int(base * activity_multiplier + goal_adjustment)


def calculate_profile_result(
    weight: float,
    height_cm: float,
    age: int,
    goal: str,
    activity_level: str
) -> dict:
    bmi_result = calculate_bmi(weight, height_cm)

    calories = calculate_daily_calories(
        weight=weight,
        height_cm=height_cm,
        age=age,
        goal=goal,
        activity_level=activity_level
    )

    return {
        "bmi": bmi_result["bmi"],
        "bmi_category": bmi_result["category"],
        "daily_calories_target": calories
    }