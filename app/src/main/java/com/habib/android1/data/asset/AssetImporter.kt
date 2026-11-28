package com.habib.android1.data.asset

import android.content.Context
import com.habib.android1.data.local.CcnaDatabase
import com.habib.android1.data.local.entity.*
import kotlinx.serialization.json.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.time.LocalDate

object AssetImporter {
    private val defaultDomains = listOf(
        DomainEntity(1, "Network Fundamentals", "Routers, switches, cabling, IPv4/IPv6 addressing, subnetting, wireless concepts, TCP/UDP.", 15, 15),
        DomainEntity(2, "Network Access", "VLANs, interswitch connectivity, Trunking (802.1Q), STP, EtherChannel, Cisco Wireless Architectures.", 20, 20),
        DomainEntity(3, "IP Connectivity", "Routing tables, static routing, OSPFv2 single-area, first hop redundancy protocols (HSRP).", 25, 25),
        DomainEntity(4, "IP Services", "NAT/PAT, NTP, DHCP, DNS, SNMP, Syslog, SSH, QoS concepts, TFTP/FTP.", 10, 10),
        DomainEntity(5, "Security Fundamentals", "Threats, security awareness, access control (MFA, TACACS+/RADIUS), Port Security, WPA3, ACLs.", 15, 15),
        DomainEntity(6, "Automation & Programmability", "REST APIs, JSON, Puppet/Chef/Ansible, Cisco DNA Center, Software-Defined Architecture.", 15, 15)
    )

    suspend fun importAssets(context: Context, database: CcnaDatabase) {
        val assetManager = context.assets

        // 0. Domains
        try {
            if (database.domainDao().getAllDomainsSync().isEmpty()) {
                database.domainDao().insertDomains(defaultDomains)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 1. Topics
        try {
            if (database.topicDao().getAllTopicsSync().isEmpty()) {
                val reader = BufferedReader(InputStreamReader(assetManager.open("topics.json")))
                val content = reader.readText()
                reader.close()
                val jsonArray = Json.parseToJsonElement(content).jsonArray
                val topics = jsonArray.map { el ->
                    val obj = el.jsonObject
                    TopicEntity(
                        ref = obj["ref"]?.jsonPrimitive?.content ?: "",
                        title = obj["title"]?.jsonPrimitive?.content ?: "",
                        blueprint = obj["blueprint"]?.jsonPrimitive?.content ?: "v2.0",
                        domainV11 = obj["domainV11"]?.jsonPrimitive?.int ?: 1,
                        domainV20 = obj["domainV20"]?.jsonPrimitive?.int ?: 1
                    )
                }
                database.topicDao().insertTopics(topics)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 2. Questions
        try {
            if (database.questionDao().getAllQuestionsSync().isEmpty()) {
                val reader = BufferedReader(InputStreamReader(assetManager.open("questions.json")))
                val content = reader.readText()
                reader.close()
                val jsonArray = Json.parseToJsonElement(content).jsonArray
                val questions = jsonArray.map { el ->
                    val obj = el.jsonObject
                    val options = obj["o"]?.jsonArray?.map { it.jsonPrimitive.content } ?: emptyList()
                    val answers = obj["a"]?.jsonArray?.map { it.jsonPrimitive.int } ?: emptyList()
                    QuestionEntity(
                        domainId = obj["d"]?.jsonPrimitive?.int ?: 1,
                        topicRef = obj["t"]?.jsonPrimitive?.content ?: "",
                        questionText = obj["q"]?.jsonPrimitive?.content ?: "",
                        optionsJson = Json.encodeToString(JsonArray.serializer(), JsonArray(options.map { JsonPrimitive(it) })),
                        answerJson = Json.encodeToString(JsonArray.serializer(), JsonArray(answers.map { JsonPrimitive(it) })),
                        explanation = obj["e"]?.jsonPrimitive?.content ?: "",
                        blueprint = obj["bp"]?.jsonPrimitive?.content ?: "both",
                        source = "built-in"
                    )
                }
                database.questionDao().insertQuestions(questions)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3. Flashcards
        try {
            if (database.flashcardDao().getBuiltInFlashcards().isEmpty()) {
                val reader = BufferedReader(InputStreamReader(assetManager.open("flashcards.json")))
                val content = reader.readText()
                reader.close()
                val jsonArray = Json.parseToJsonElement(content).jsonArray
                val today = LocalDate.now().toString()
                val flashcards = jsonArray.map { el ->
                    val arr = el.jsonArray
                    FlashcardEntity(
                        domainId = arr[0].jsonPrimitive.int,
                        question = arr[1].jsonPrimitive.content,
                        answer = arr[2].jsonPrimitive.content,
                        box = 1,
                        nextReview = today,
                        source = "built-in"
                    )
                }
                database.flashcardDao().insertFlashcards(flashcards)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 4. Commands
        try {
            val reader = BufferedReader(InputStreamReader(assetManager.open("commands.json")))
            val content = reader.readText()
            reader.close()
            val jsonArray = Json.parseToJsonElement(content).jsonArray
            val commands = jsonArray.map { el ->
                val arr = el.jsonArray
                CommandEntity(
                    category = arr[0].jsonPrimitive.content,
                    device = arr[1].jsonPrimitive.content,
                    mode = arr[2].jsonPrimitive.content,
                    command = arr[3].jsonPrimitive.content,
                    description = arr[4].jsonPrimitive.content
                )
            }
            database.commandDao().insertCommands(commands)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 5. Labs
        try {
            if (database.labDao().getBuiltInLabs().isEmpty()) {
                val reader = BufferedReader(InputStreamReader(assetManager.open("labs.json")))
                val content = reader.readText()
                reader.close()
                val jsonArray = Json.parseToJsonElement(content).jsonArray
                val labs = jsonArray.map { el ->
                    val obj = el.jsonObject
                    LabEntity(
                        name = obj["name"]?.jsonPrimitive?.content ?: "",
                        domainId = obj["d"]?.jsonPrimitive?.int ?: 1,
                        level = obj["level"]?.jsonPrimitive?.content ?: "Beginner",
                        description = obj["desc"]?.jsonPrimitive?.content ?: "",
                        verifyCommands = obj["verify"]?.jsonPrimitive?.content ?: "",
                        status = "NotStarted",
                        source = "built-in"
                    )
                }
                database.labDao().insertLabs(labs)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
