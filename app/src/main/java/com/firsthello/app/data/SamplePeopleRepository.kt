package com.firsthello.app.data

import com.firsthello.app.model.ChatGoal
import com.firsthello.app.model.Person

class SamplePeopleRepository : PeopleRepository {

    override fun getSuggestions(goal: ChatGoal): List<Person> =
        samplePeople.filter { it.goal == goal }

    private companion object {
        val samplePeople = listOf(
            Person(
                id = "rafi",
                name = "Rafi Ahmed",
                reason = "In your contacts",
                isActiveNow = true,
                goal = ChatGoal.KNOWN_PEOPLE,
                openers = listOf(
                    "Hey Rafi, I just joined. Are you around?",
                    "Found you here! How's your week?",
                    "Free for a quick call later?",
                ),
                reply = "You're here too! Free this evening for a call?",
                quickReplies = listOf("Yes, 8 pm works", "Tomorrow is better", "Call me anytime"),
            ),
            Person(
                id = "nadia",
                name = "Nadia Islam",
                reason = "In your contacts",
                isActiveNow = true,
                goal = ChatGoal.KNOWN_PEOPLE,
                openers = listOf(
                    "Nadia! It's been a while. How are you?",
                    "Just joined. Is the group here too?",
                    "Any plans for the weekend?",
                ),
                reply = "So good to hear from you! Shall I add you to our group?",
                quickReplies = listOf("Yes, add me", "Who's in it?", "Let's catch up first"),
            ),
            Person(
                id = "tanvir",
                name = "Tanvir Hasan",
                reason = "In your contacts",
                isActiveNow = false,
                goal = ChatGoal.KNOWN_PEOPLE,
                openers = listOf(
                    "Hi Tanvir, trying this app out. Say hi!",
                    "Did you watch the match?",
                    "Lunch this week?",
                ),
                reply = "Hi! Lunch on Thursday?",
                quickReplies = listOf("Thursday is good", "Friday instead?", "Where?"),
            ),
            Person(
                id = "maya",
                name = "Maya",
                reason = "Also likes street food",
                isActiveNow = true,
                goal = ChatGoal.NEW_PEOPLE,
                openers = listOf(
                    "Hi Maya! What's the best street food you've had?",
                    "Fuchka or chotpoti?",
                    "What should I try first in your city?",
                ),
                reply = "Fuchka, every time. What about you?",
                quickReplies = listOf("Same here!", "Chotpoti for me", "Where do you go for it?"),
            ),
            Person(
                id = "daniel",
                name = "Daniel",
                reason = "Also learning English",
                isActiveNow = true,
                goal = ChatGoal.NEW_PEOPLE,
                openers = listOf(
                    "Hi Daniel! How long have you been learning?",
                    "Want to practise together?",
                    "What helped you the most so far?",
                ),
                reply = "About a year. Want to practise ten minutes a day?",
                quickReplies = listOf("Yes, let's do it", "What time suits you?", "Text or voice?"),
            ),
            Person(
                id = "aisha",
                name = "Aisha",
                reason = "Also into photography",
                isActiveNow = false,
                goal = ChatGoal.NEW_PEOPLE,
                openers = listOf(
                    "Hi Aisha! What do you like to photograph?",
                    "Phone or camera?",
                    "What's your favourite photo you've taken?",
                ),
                reply = "Mostly streets at sunrise. Shall I show you one?",
                quickReplies = listOf("Yes please", "I'll share one too", "Which city?"),
            ),
        )
    }
}