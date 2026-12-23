package com.firsthello.app.data

import com.firsthello.app.model.ChatGoal
import com.firsthello.app.model.Person

interface PeopleRepository {
    fun getSuggestions(goal: ChatGoal): List<Person>
}