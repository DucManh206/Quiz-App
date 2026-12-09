package com.example.data.local

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.security.MessageDigest

class QuizSeedInitializer(private val dao: QuizDao) {
    private val seedMutex = Mutex()

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        seedMutex.withLock {
            if (dao.getUserCount() == 0) {
                seedInitialDatabase()
            } else {
                // Dành cho thiết bị nâng cấp từ DB v1 -> v2: tự động thêm danh mục mẫu & gán cho 6 chủ đề sẵn có
                ensureDefaultCategoriesSeeded()
            }
        }
    }

    private suspend fun seedInitialDatabase() {
        val now = System.currentTimeMillis()
        val hour = 3_600_000L
        val day = 24 * hour

        val adminId = dao.insertUser(
            UserEntity(
                username = "admin",
                passwordHash = hashPassword("admin123"),
                role = UserRole.ADMIN,
                createdAt = now - 30 * day
            )
        )
        val minhAnhId = dao.insertUser(
            UserEntity(
                username = "MinhAnh",
                passwordHash = hashPassword("12345678"),
                role = UserRole.PLAYER,
                createdAt = now - 20 * day
            )
        )
        val quocBaoId = dao.insertUser(
            UserEntity(
                username = "QuocBao",
                passwordHash = hashPassword("12345678"),
                role = UserRole.PLAYER,
                createdAt = now - 15 * day
            )
        )
        val thaoVyId = dao.insertUser(
            UserEntity(
                username = "ThaoVy",
                passwordHash = hashPassword("12345678"),
                role = UserRole.PLAYER,
                createdAt = now - 10 * day
            )
        )

        val cScience = dao.insertCategory(
            QuizCategoryEntity(
                name = "Khoa học & Tự nhiên",
                description = "Khám phá khoa học, toán học và thế giới địa lý quanh ta.",
                iconKey = "science",
                colorKey = "teal",
                ownerUserId = null
            )
        )
        val cTechGeneral = dao.insertCategory(
            QuizCategoryEntity(
                name = "Công nghệ & Tổng hợp",
                description = "Kiến thức nền tảng, công nghệ số và tư duy hiện đại.",
                iconKey = "tech",
                colorKey = "indigo",
                ownerUserId = null
            )
        )
        val cSociety = dao.insertCategory(
            QuizCategoryEntity(
                name = "Lịch sử & Xã hội",
                description = "Dấu ấn lịch sử Việt Nam, văn hóa và tri thức xã hội.",
                iconKey = "history",
                colorKey = "crimson",
                ownerUserId = null
            )
        )

        val tGeneral = dao.insertTopic(TopicEntity(name = "Kiến thức tổng hợp", iconKey = "general", categoryId = cTechGeneral))
        val tScience = dao.insertTopic(TopicEntity(name = "Khoa học", iconKey = "science", categoryId = cScience))
        val tTech = dao.insertTopic(TopicEntity(name = "Công nghệ", iconKey = "tech", categoryId = cTechGeneral))
        val tMath = dao.insertTopic(TopicEntity(name = "Toán học", iconKey = "math", categoryId = cScience))
        val tHistory = dao.insertTopic(TopicEntity(name = "Lịch sử Việt Nam", iconKey = "history", categoryId = cSociety))
        val tGeo = dao.insertTopic(TopicEntity(name = "Địa lý", iconKey = "geography", categoryId = cScience))

        // Danh mục cá nhân mẫu cho MinhAnh
        val personalFavId = dao.insertCategory(
            QuizCategoryEntity(
                name = "Ôn luyện mỗi ngày",
                description = "Bộ chủ đề yêu thích luyện nhanh 5 phút mỗi sáng.",
                iconKey = "star",
                colorKey = "amber",
                ownerUserId = minhAnhId
            )
        )
        dao.insertCategoryTopicRefs(
            listOf(
                CategoryTopicCrossRef(personalFavId, tGeneral),
                CategoryTopicCrossRef(personalFavId, tScience)
            )
        )

        val seedQuestions = listOf(
            // 1. Kiến thức tổng hợp
            QuestionEntity(topicId = tGeneral, content = "Thủ đô của Việt Nam là gì?", optionA = "Hà Nội", optionB = "Huế", optionC = "Đà Nẵng", optionD = "TP.HCM", correctIndex = 0),
            QuestionEntity(topicId = tGeneral, content = "2 + 2 × 3 = ?", optionA = "12", optionB = "8", optionC = "10", optionD = "6", correctIndex = 1),
            QuestionEntity(topicId = tGeneral, content = "Ngôn ngữ lập trình chính của Android là?", optionA = "Java", optionB = "Python", optionC = "C#", optionD = "Kotlin", correctIndex = 3),
            QuestionEntity(topicId = tGeneral, content = "Hành tinh nào gần Mặt Trời nhất?", optionA = "Trái Đất", optionB = "Sao Hỏa", optionC = "Sao Thủy", optionD = "Sao Kim", correctIndex = 2),
            QuestionEntity(topicId = tGeneral, content = "Màu nào tạo từ đỏ + xanh dương?", optionA = "Vàng", optionB = "Tím", optionC = "Cam", optionD = "Xanh lá", correctIndex = 1),

            // 2. Khoa học
            QuestionEntity(topicId = tScience, content = "Công thức hóa học của nước là gì?", optionA = "CO₂", optionB = "H₂O", optionC = "NaCl", optionD = "O₂", correctIndex = 1),
            QuestionEntity(topicId = tScience, content = "Khí nào chiếm tỷ lệ lớn nhất trong khí quyển Trái Đất?", optionA = "Oxy", optionB = "Carbonic", optionC = "Nitơ", optionD = "Hydro", correctIndex = 2),
            QuestionEntity(topicId = tScience, content = "Cơ quan nào bơm máu đi khắp cơ thể người?", optionA = "Phổi", optionB = "Gan", optionC = "Tim", optionD = "Thận", correctIndex = 2),
            QuestionEntity(topicId = tScience, content = "Đơn vị đo cường độ dòng điện trong hệ SI là gì?", optionA = "Ampe (A)", optionB = "Vôn (V)", optionC = "Oát (W)", optionD = "Ôm (Ω)", correctIndex = 0),
            QuestionEntity(topicId = tScience, content = "Quá trình cây xanh dùng ánh sáng tạo chất hữu cơ gọi là gì?", optionA = "Hô hấp", optionB = "Lên men", optionC = "Bay hơi", optionD = "Quang hợp", correctIndex = 3),

            // 3. Công nghệ
            QuestionEntity(topicId = tTech, content = "Jetpack Compose là bộ công cụ UI khai báo của nền tảng nào?", optionA = "Android", optionB = "Windows", optionC = "macOS", optionD = "Linux CLI", correctIndex = 0),
            QuestionEntity(topicId = tTech, content = "SQLite trong Android thường được truy cập qua thư viện Jetpack nào?", optionA = "Retrofit", optionB = "Room", optionC = "Glide", optionD = "ExoPlayer", correctIndex = 1),
            QuestionEntity(topicId = tTech, content = "HTTP là viết tắt của cụm từ nào?", optionA = "HyperText Transfer Protocol", optionB = "High Transmission Text Path", optionC = "Host Terminal Transfer Process", optionD = "Hyperlink Tool Transport Port", correctIndex = 0),
            QuestionEntity(topicId = tTech, content = "1 Kilobyte (KB) theo chuẩn nhị phân cũ thường bằng bao nhiêu Byte?", optionA = "512", optionB = "1000", optionC = "1024", optionD = "2048", correctIndex = 2),
            QuestionEntity(topicId = tTech, content = "Material Design 3 còn được Google gọi với tên nào?", optionA = "Holo UI", optionB = "Metro", optionC = "Fluent", optionD = "Material You", correctIndex = 3),

            // 4. Toán học
            QuestionEntity(topicId = tMath, content = "Tổng ba góc trong của một tam giác phẳng bằng bao nhiêu độ?", optionA = "90°", optionB = "180°", optionC = "270°", optionD = "360°", correctIndex = 1),
            QuestionEntity(topicId = tMath, content = "Căn bậc hai số học của 144 là bao nhiêu?", optionA = "11", optionB = "12", optionC = "14", optionD = "16", correctIndex = 1),
            QuestionEntity(topicId = tMath, content = "Số nguyên tố chẵn duy nhất là số nào?", optionA = "0", optionB = "2", optionC = "4", optionD = "6", correctIndex = 1),
            QuestionEntity(topicId = tMath, content = "Chu vi hình tròn bán kính r được tính theo công thức nào?", optionA = "2πr", optionB = "πr²", optionC = "πr", optionD = "4πr", correctIndex = 0),
            QuestionEntity(topicId = tMath, content = "Giá trị của 3⁴ là bao nhiêu?", optionA = "27", optionB = "64", optionC = "81", optionD = "96", correctIndex = 2),

            // 5. Lịch sử Việt Nam
            QuestionEntity(topicId = tHistory, content = "Ai là vị vua dời đô từ Hoa Lư ra Đại La (Thăng Long) năm 1010?", optionA = "Đinh Bộ Lĩnh", optionB = "Lý Thái Tổ", optionC = "Lê Lợi", optionD = "Trần Thái Tông", correctIndex = 1),
            QuestionEntity(topicId = tHistory, content = "Chiến thắng Bạch Đằng năm 938 gắn liền với danh tướng nào?", optionA = "Ngô Quyền", optionB = "Lý Thường Kiệt", optionC = "Trần Hưng Đạo", optionD = "Quang Trung", correctIndex = 0),
            QuestionEntity(topicId = tHistory, content = "Chiến thắng Điện Biên Phủ lừng lẫy năm châu diễn ra vào năm nào?", optionA = "1945", optionB = "1954", optionC = "1968", optionD = "1975", correctIndex = 1),
            QuestionEntity(topicId = tHistory, content = "Cuộc khởi nghĩa Lam Sơn do ai lãnh đạo?", optionA = "Nguyễn Huệ", optionB = "Lê Lợi", optionC = "Hai Bà Trưng", optionD = "Phùng Hưng", correctIndex = 1),
            QuestionEntity(topicId = tHistory, content = "Quốc hiệu đầu tiên của nước ta dưới thời các Vua Hùng là gì?", optionA = "Âu Lạc", optionB = "Đại Cồ Việt", optionC = "Văn Lang", optionD = "Đại Việt", correctIndex = 2),

            // 6. Địa lý
            QuestionEntity(topicId = tGeo, content = "Đỉnh núi cao nhất Việt Nam và bán đảo Đông Dương là gì?", optionA = "Bạch Mã", optionB = "Fansipan", optionC = "Langbiang", optionD = "Bà Đen", correctIndex = 1),
            QuestionEntity(topicId = tGeo, content = "Con sông nào dài nhất trên thế giới?", optionA = "Sông Mê Kông", optionB = "Sông Nile", optionC = "Sông Mississippi", optionD = "Sông Trường Giang", correctIndex = 1),
            QuestionEntity(topicId = tGeo, content = "Đại dương nào có diện tích lớn nhất trên Trái Đất?", optionA = "Đại Tây Dương", optionB = "Ấn Độ Dương", optionC = "Bắc Băng Dương", optionD = "Thái Bình Dương", correctIndex = 3),
            QuestionEntity(topicId = tGeo, content = "Vịnh Hạ Long thuộc tỉnh nào của Việt Nam?", optionA = "Hải Phòng", optionB = "Quảng Ninh", optionC = "Thanh Hóa", optionD = "Khánh Hòa", correctIndex = 1),
            QuestionEntity(topicId = tGeo, content = "Châu lục nào có diện tích lớn nhất thế giới?", optionA = "Châu Âu", optionB = "Châu Phi", optionC = "Châu Á", optionD = "Châu Mỹ", correctIndex = 2)
        )
        dao.insertQuestions(seedQuestions)

        val seedAttempts = listOf(
            attempt(minhAnhId, tGeneral, "Kiến thức tổng hợp", 4, 1, 0, 5, now - 2 * hour),
            attempt(minhAnhId, tScience, "Khoa học", 5, 0, 0, 5, now - 1 * day),
            attempt(minhAnhId, tTech, "Công nghệ", 3, 1, 1, 5, now - 2 * day),

            attempt(adminId, tTech, "Công nghệ", 5, 0, 0, 5, now - 4 * hour),
            attempt(adminId, tGeneral, "Kiến thức tổng hợp", 4, 1, 0, 5, now - 3 * day),

            attempt(quocBaoId, tMath, "Toán học", 4, 1, 0, 5, now - 3 * hour),
            attempt(quocBaoId, tHistory, "Lịch sử Việt Nam", 4, 0, 1, 5, now - 1 * day - 4 * hour),
            attempt(quocBaoId, tGeo, "Địa lý", 3, 2, 0, 5, now - 2 * day - 2 * hour),
            attempt(quocBaoId, tGeneral, "Kiến thức tổng hợp", 4, 1, 0, 5, now - 4 * day),
            attempt(quocBaoId, tMath, "Toán học", 3, 1, 1, 5, now - 5 * day),

            attempt(thaoVyId, tHistory, "Lịch sử Việt Nam", 5, 0, 0, 5, now - 45 * 60_000L),
            attempt(thaoVyId, tGeo, "Địa lý", 4, 1, 0, 5, now - 6 * hour),
            attempt(thaoVyId, tGeneral, "Kiến thức tổng hợp", 5, 0, 0, 5, now - 1 * day - 2 * hour),
            attempt(thaoVyId, tScience, "Khoa học", 4, 1, 0, 5, now - 2 * day - 5 * hour),
            attempt(thaoVyId, tTech, "Công nghệ", 5, 0, 0, 5, now - 3 * day - 3 * hour),
            attempt(thaoVyId, tMath, "Toán học", 4, 0, 1, 5, now - 4 * day - 2 * hour),
            attempt(thaoVyId, tHistory, "Lịch sử Việt Nam", 4, 1, 0, 5, now - 6 * day),
            attempt(thaoVyId, tGeo, "Địa lý", 4, 1, 0, 5, now - 7 * day)
        )
        dao.insertAttempts(seedAttempts)
    }

    private suspend fun ensureDefaultCategoriesSeeded() {
        if (dao.getSystemCategoryCount() > 0) return

        val cScience = dao.insertCategory(
            QuizCategoryEntity(
                name = "Khoa học & Tự nhiên",
                description = "Khám phá khoa học, toán học và thế giới địa lý quanh ta.",
                iconKey = "science",
                colorKey = "teal",
                ownerUserId = null
            )
        )
        val cTechGeneral = dao.insertCategory(
            QuizCategoryEntity(
                name = "Công nghệ & Tổng hợp",
                description = "Kiến thức nền tảng, công nghệ số và tư duy hiện đại.",
                iconKey = "tech",
                colorKey = "indigo",
                ownerUserId = null
            )
        )
        val cSociety = dao.insertCategory(
            QuizCategoryEntity(
                name = "Lịch sử & Xã hội",
                description = "Dấu ấn lịch sử Việt Nam, văn hóa và tri thức xã hội.",
                iconKey = "history",
                colorKey = "crimson",
                ownerUserId = null
            )
        )

        val existingTopics = dao.getAllTopicsOnce()
        existingTopics.forEach { topic ->
            if (topic.categoryId == null && topic.ownerUserId == null) {
                val targetCatId = when (topic.iconKey) {
                    "science", "math", "geography" -> cScience
                    "history" -> cSociety
                    else -> cTechGeneral
                }
                dao.updateTopicCategory(topic.id, targetCatId)
            }
        }

        val minhAnh = dao.findUserByUsername("MinhAnh")
        if (minhAnh != null) {
            val favId = dao.insertCategory(
                QuizCategoryEntity(
                    name = "Ôn luyện mỗi ngày",
                    description = "Bộ chủ đề yêu thích luyện nhanh 5 phút mỗi sáng.",
                    iconKey = "star",
                    colorKey = "amber",
                    ownerUserId = minhAnh.id
                )
            )
            val refs = existingTopics.take(2).map { CategoryTopicCrossRef(favId, it.id) }
            if (refs.isNotEmpty()) {
                dao.insertCategoryTopicRefs(refs)
            }
        }
    }

    private fun attempt(
        userId: Long,
        topicId: Long,
        topicName: String,
        correct: Int,
        wrong: Int,
        timeout: Int,
        total: Int,
        playedAt: Long
    ): QuizAttemptEntity = QuizAttemptEntity(
        userId = userId,
        topicId = topicId,
        topicNameSnapshot = topicName,
        correctCount = correct,
        wrongCount = wrong,
        timeoutCount = timeout,
        totalQuestions = total,
        scorePercent = if (total > 0) (correct * 100) / total else 0,
        playedAt = playedAt
    )

    companion object {
        fun hashPassword(raw: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest(raw.toByteArray(Charsets.UTF_8))
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
