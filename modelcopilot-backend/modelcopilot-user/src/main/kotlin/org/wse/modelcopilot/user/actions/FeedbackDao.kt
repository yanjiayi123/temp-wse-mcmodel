package org.wse.modelcopilot.user.actions

import com.mongodb.client.MongoCollection
import com.mongodb.client.model.Filters
import org.bson.types.ObjectId
import org.wse.modelcopilot.user.tables.Feedback

class FeedbackDao(private val collection: MongoCollection<Feedback>) {
    fun addFeedback(feedback: Feedback) {
        collection.insertOne(feedback)
    }

    fun getById(id: String): Feedback? = collection.find(Filters.eq("_id", ObjectId(id))).first()

    fun getAll(): List<Feedback> = collection.find().toList()
}