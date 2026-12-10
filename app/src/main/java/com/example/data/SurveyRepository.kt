package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.Flow

class SurveyRepository(private val surveyDao: SurveyDao) {

    val allSurveys: Flow<List<SurveyEntity>> = surveyDao.getAllSurveys()

    suspend fun insertLocalSurvey(survey: SurveyEntity): Long {
        return surveyDao.insertSurvey(survey)
    }

    suspend fun updateLocalSurvey(survey: SurveyEntity) {
        surveyDao.updateSurvey(survey)
    }

    suspend fun getSurveyById(id: Int): SurveyEntity? {
        return surveyDao.getSurveyById(id)
    }

    suspend fun deleteAll() {
        surveyDao.deleteAllSurveys()
    }

    suspend fun deleteSurveyById(id: Int) {
        surveyDao.deleteSurveyById(id)
    }
}
