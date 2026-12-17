package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.ProposalChoice
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.choiceDataStore by preferencesDataStore(name = "jasmine_possibility_prefs")

class ChoiceRepository(private val context: Context) {

    private val choiceKey = stringPreferencesKey("final_proposal_choice")

    val savedChoice: Flow<ProposalChoice> = context.choiceDataStore.data.map { prefs ->
        ProposalChoice.fromStorageKey(prefs[choiceKey])
    }

    suspend fun saveChoice(choice: ProposalChoice) {
        context.choiceDataStore.edit { prefs ->
            prefs[choiceKey] = choice.storageKey
        }
    }
}
