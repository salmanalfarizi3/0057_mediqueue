package com.example.medique.data.repository

import com.example.medique.data.local.LocalTicketStorage
import com.example.medique.data.model.LocalTicketFile

class LocalTicketRepository(
    private val localTicketStorage: LocalTicketStorage
) {
    suspend fun saveTicket(ticket: LocalTicketFile): Result<LocalTicketFile> {
        return localTicketStorage.saveTicket(ticket)
    }

    suspend fun getAllTickets(): List<LocalTicketFile> {
        return localTicketStorage.getAllTickets()
    }

    suspend fun searchTickets(query: String): List<LocalTicketFile> {
        return localTicketStorage.searchTickets(query)
    }

    suspend fun updatePersonalNote(fileName: String, newNote: String): Result<LocalTicketFile> {
        return localTicketStorage.updatePersonalNote(fileName, newNote)
    }

    suspend fun deleteTicket(fileName: String): Result<Unit> {
        return localTicketStorage.deleteTicket(fileName)
    }
}