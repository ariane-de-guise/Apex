package cstjean.mobile2.mobile2_tp1.database

import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.data.TypeActivity
import cstjean.mobile2.mobile2_tp1.database.entity.ExerciseEntity
import cstjean.mobile2.mobile2_tp1.database.relation.SessionWithExercises
import cstjean.mobile2.mobile2_tp1.network.MoveBaseExerciseDto

fun SessionWithExercises.toModel(): Session = Session(
    id = session.id,
    completed = session.completed,
    isFavorite = session.isFavorite,
    exercises = exercises.map { it.toModel() }
)

fun ExerciseEntity.toModel(): Exercise = Exercise(
    id = id,
    title = title,
    type = type,
    place = place,
    isOutside = isOutside,
    intensity = intensity,
    note = note,
    moveBaseId = moveBaseId,
    category = category,
    equipment = equipment,
    target = target,
    muscleGroup = muscleGroup,
    secondaryMuscles = secondaryMuscles,
    instructionSteps = instructionSteps,
    imageUrl = imageUrl,
    gifUrl = gifUrl,
    sets = sets,
    reps = reps,
    load = load
)

fun Exercise.toEntity(sessionId: Int): ExerciseEntity = ExerciseEntity(
    id = id,
    sessionId = sessionId,
    title = title,
    type = type,
    place = place,
    isOutside = isOutside,
    intensity = intensity,
    note = note,
    moveBaseId = moveBaseId,
    category = category,
    equipment = equipment,
    target = target,
    muscleGroup = muscleGroup,
    secondaryMuscles = secondaryMuscles,
    instructionSteps = instructionSteps,
    imageUrl = imageUrl,
    gifUrl = gifUrl,
    sets = sets,
    reps = reps,
    load = load
)

// Mapper : Convertit le DTO réseau vers l'objet du modèle
// (un exercice MoveBase est un exercice de musculation)
fun MoveBaseExerciseDto.toModel(): Exercise = Exercise(
    title = name.trim(),
    type = TypeActivity.MUSCILATION,
    moveBaseId = id,
    category = category,
    equipment = equipment,
    target = target,
    muscleGroup = muscleGroup,
    secondaryMuscles = secondaryMuscles,
    instructionSteps = instructionSteps,
    imageUrl = imageUrl,
    gifUrl = gifUrl
)
