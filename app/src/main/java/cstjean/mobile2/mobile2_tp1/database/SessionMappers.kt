package cstjean.mobile2.mobile2_tp1.database

import cstjean.mobile2.mobile2_tp1.data.Exercise
import cstjean.mobile2.mobile2_tp1.data.Session
import cstjean.mobile2.mobile2_tp1.database.entity.ExerciseEntity
import cstjean.mobile2.mobile2_tp1.database.entity.SessionEntity
import cstjean.mobile2.mobile2_tp1.database.relation.SessionWithExercises
import cstjean.mobile2.mobile2_tp1.network.MoveBaseExerciseDto

fun SessionWithExercises.toModel(): Session = Session(
    id = session.id,
    title = session.title,
    type = session.type,
    place = session.place,
    isOutside = session.isOutside,
    intensity = session.intensity,
    note = session.note,
    completed = session.completed,
    isFavorite = session.isFavorite,
    exercises = exercises.map { it.toModel() }
)

fun Session.toEntity(): SessionEntity = SessionEntity(
    id = id,
    title = title,
    type = type,
    place = place,
    isOutside = isOutside,
    intensity = intensity,
    note = note,
    completed = completed,
    isFavorite = isFavorite
)

fun ExerciseEntity.toModel(): Exercise = Exercise(
    id = id,
    title = title,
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
    load = load,
    completed = completed
)

fun Exercise.toEntity(sessionId: Int): ExerciseEntity = ExerciseEntity(
    id = id,
    sessionId = sessionId,
    title = title,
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
    load = load,
    completed = completed
)

fun MoveBaseExerciseDto.toModel(): Exercise = Exercise(
    title = name.trim(),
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
