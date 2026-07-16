package com.example.data.model

import kotlin.random.Random

data class MathQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctAnswer: String,
    val explanation: String,
    val category: String,
    val difficulty: String
)

object MathQuestionGenerator {

    fun generateQuestions(category: String, difficulty: String, count: Int = 5): List<MathQuestion> {
        val questions = mutableListOf<MathQuestion>()
        val random = Random(System.currentTimeMillis())

        for (i in 1..count) {
            val q = when (category) {
                "Phép cộng" -> generateAdditionQuestion(i, difficulty, random)
                "Phép trừ" -> generateSubtractionQuestion(i, difficulty, random)
                "Phép nhân" -> generateMultiplicationQuestion(i, difficulty, random)
                "Phép chia" -> generateDivisionQuestion(i, difficulty, random)
                "Phân số" -> generateFractionQuestion(i, difficulty, random)
                "Hình học" -> generateGeometryQuestion(i, difficulty, random)
                "Tìm ẩn số X" -> generateEquationQuestion(i, difficulty, random)
                else -> generateAdditionQuestion(i, difficulty, random)
            }
            questions.add(q)
        }
        return questions
    }

    private fun generateAdditionQuestion(id: Int, difficulty: String, random: Random): MathQuestion {
        val (min, max) = when (difficulty) {
            "Dễ" -> Pair(5, 30)
            "Trung bình" -> Pair(30, 99)
            else -> Pair(100, 500)
        }
        val a = random.nextInt(min, max)
        val b = random.nextInt(min, max)
        val correct = a + b

        val scenarioTemplates = listOf(
            "Mẹ đi chợ mua $a quả táo đỏ và $b quả táo xanh. Hỏi mẹ có tất cả bao nhiêu quả táo?",
            "Lớp 3A có $a bạn nam, lớp có thêm $b bạn nữ. Hỏi lớp 3A có tổng cộng bao nhiêu học sinh?",
            "Tèo có $a viên bi, Tí tặng thêm cho Tèo $b viên bi nữa. Hỏi bây giờ Tèo có bao nhiêu viên bi?",
            "Một cửa hàng buổi sáng bán được $a chiếc bánh, buổi chiều bán được $b chiếc bánh. Hỏi cả ngày cửa hàng bán được bao nhiêu chiếc bánh?"
        )

        val text = scenarioTemplates[random.nextInt(scenarioTemplates.size)]
        val options = generateOptions(correct, random)

        return MathQuestion(
            id = id,
            question = "$text\n\nPhép tính: $a + $b = ?",
            options = options,
            correctAnswer = correct.toString(),
            explanation = "Để tìm tổng số lượng, chúng ta thực hiện phép tính cộng:\n\n  $a + $b = $correct\n\nVậy đáp án chính xác là $correct.",
            category = "Phép cộng",
            difficulty = difficulty
        )
    }

    private fun generateSubtractionQuestion(id: Int, difficulty: String, random: Random): MathQuestion {
        val (min, max) = when (difficulty) {
            "Dễ" -> Pair(10, 50)
            "Trung bình" -> Pair(50, 150)
            else -> Pair(150, 999)
        }
        val a = random.nextInt(min, max)
        val b = random.nextInt(min / 2, a) // Ensure b < a
        val correct = a - b

        val scenarioTemplates = listOf(
            "Cửa hàng có $a mét vải, đã bán đi $b mét vải. Hỏi cửa hàng còn lại bao nhiêu mét vải?",
            "Vườn nhà Lan có $a cây cam, cơn bão làm gãy $b cây. Hỏi vườn nhà Lan còn bao nhiêu cây cam lành lặn?",
            "Một cuốn sách dày $a trang, bạn Nam đã đọc được $b trang. Hỏi bạn Nam còn phải đọc bao nhiêu trang nữa thì hết cuốn sách?",
            "Trang trại có $a con gà. Người ta bán đi $b con gà. Hỏi trang trại còn lại bao nhiêu con gà?"
        )

        val text = scenarioTemplates[random.nextInt(scenarioTemplates.size)]
        val options = generateOptions(correct, random)

        return MathQuestion(
            id = id,
            question = "$text\n\nPhép tính: $a - $b = ?",
            options = options,
            correctAnswer = correct.toString(),
            explanation = "Để tìm số lượng còn lại, chúng ta thực hiện phép tính trừ:\n\n  $a - $b = $correct\n\nVậy đáp án chính xác là $correct.",
            category = "Phép trừ",
            difficulty = difficulty
        )
    }

    private fun generateMultiplicationQuestion(id: Int, difficulty: String, random: Random): MathQuestion {
        val (factorA, factorB) = when (difficulty) {
            "Dễ" -> Pair(2..9, 2..9)
            "Trung bình" -> Pair(10..25, 2..9)
            else -> Pair(20..99, 10..30)
        }
        val a = random.nextInt(factorA.first, factorA.last + 1)
        val b = random.nextInt(factorB.first, factorB.last + 1)
        val correct = a * b

        val scenarioTemplates = listOf(
            "Mỗi hộp bánh chứa đúng $a chiếc bánh ngọt. Hỏi $b hộp bánh như thế có tất cả bao nhiêu chiếc bánh ngọt?",
            "Mỗi bạn học sinh được phát $a quyển vở. Hỏi một nhóm gồm $b học sinh sẽ được phát tất cả bao nhiêu quyển vở?",
            "Mỗi ngày Tèo tiết kiệm được $a nghìn đồng. Hỏi sau $b ngày, Tèo tiết kiệm được bao nhiêu nghìn đồng?",
            "Quãng đường từ nhà đến trường dài $a km. Mỗi tuần Nam đi học đi về tổng cộng $b lần. Hỏi tổng quãng đường Nam đi là bao nhiêu km?"
        )

        val text = scenarioTemplates[random.nextInt(scenarioTemplates.size)]
        val options = generateOptions(correct, random)

        return MathQuestion(
            id = id,
            question = "$text\n\nPhép tính: $a × $b = ?",
            options = options,
            correctAnswer = correct.toString(),
            explanation = "Để tìm tổng số lượng lặp lại, chúng ta thực hiện phép tính nhân:\n\n  $a × $b = $correct\n\nVậy đáp án chính xác là $correct.",
            category = "Phép nhân",
            difficulty = difficulty
        )
    }

    private fun generateDivisionQuestion(id: Int, difficulty: String, random: Random): MathQuestion {
        val divisor = when (difficulty) {
            "Dễ" -> random.nextInt(2, 9)
            "Trung bình" -> random.nextInt(3, 15)
            else -> random.nextInt(11, 30)
        }
        val quotient = when (difficulty) {
            "Dễ" -> random.nextInt(2, 10)
            "Trung bình" -> random.nextInt(10, 40)
            else -> random.nextInt(30, 99)
        }
        val dividend = divisor * quotient
        val correct = quotient

        val scenarioTemplates = listOf(
            "Có $dividend viên kẹo chia đều cho $divisor bạn. Hỏi mỗi bạn nhận được bao nhiêu viên kẹo?",
            "Người ta xếp $dividend quả táo vào các hộp, mỗi hộp có $divisor quả. Hỏi xếp được bao nhiêu hộp táo?",
            "Một sợi dây dài $dividend cm được cắt thành $divisor đoạn bằng nhau. Hỏi mỗi đoạn dây dài bao nhiêu cm?",
            "Bác nông dân thu hoạch được $dividend kg khoai tây, bác đóng đều vào $divisor bao tải. Hỏi mỗi bao tải chứa bao nhiêu kg khoai tây?"
        )

        val text = scenarioTemplates[random.nextInt(scenarioTemplates.size)]
        val options = generateOptions(correct, random)

        return MathQuestion(
            id = id,
            question = "$text\n\nPhép tính: $dividend ÷ $divisor = ?",
            options = options,
            correctAnswer = correct.toString(),
            explanation = "Để chia đều số lượng vào các phần, chúng ta thực hiện phép tính chia:\n\n  $dividend ÷ $divisor = $correct\n\nVậy đáp án chính xác là $correct.",
            category = "Phép chia",
            difficulty = difficulty
        )
    }

    private fun generateFractionQuestion(id: Int, difficulty: String, random: Random): MathQuestion {
        return if (difficulty == "Dễ") {
            // Concept of fractions
            val denominator = random.nextInt(3, 10)
            val numerator = random.nextInt(1, denominator)
            val correct = "$numerator/$denominator"

            val options = listOf(
                "$numerator/$denominator",
                "${numerator + 1}/$denominator",
                "$denominator/$numerator",
                "1/$denominator"
            ).shuffled()

            MathQuestion(
                id = id,
                question = "Một chiếc bánh pizza được cắt thành $denominator phần bằng nhau. Bạn Tèo đã ăn hết $numerator phần bánh đó. Hỏi phân số chỉ số phần bánh pizza bạn Tèo đã ăn là bao nhiêu?",
                options = options,
                correctAnswer = correct,
                explanation = "Chiếc bánh được chia làm $denominator phần bằng nhau (mẫu số là $denominator). Tèo ăn $numerator phần (tử số là $numerator).\n\nNhư vậy, phân số biểu thị phần bánh Tèo đã ăn là: $numerator/$denominator.",
                category = "Phân số",
                difficulty = difficulty
            )
        } else {
            // Fraction arithmetic
            val denom = random.nextInt(3, 8)
            val num1 = random.nextInt(1, denom / 2 + 1)
            val num2 = random.nextInt(1, denom / 2 + 1)
            val sumNum = num1 + num2
            val correct = "$sumNum/$denom"

            val options = listOf(
                "$sumNum/$denom",
                "${num1 * num2}/$denom",
                "${num1 + num2}/${denom * 2}",
                "${num1 + num2 + 1}/$denom"
            ).shuffled()

            MathQuestion(
                id = id,
                question = "Hãy tính tổng hai phân số sau:\n\n  $num1/$denom  +  $num2/$denom  =  ?",
                options = options,
                correctAnswer = correct,
                explanation = "Để cộng hai phân số cùng mẫu số, ta cộng các tử số với nhau và giữ nguyên mẫu số:\n\n  ($num1 + $num2) / $denom = $sumNum/$denom.\n\nĐáp án đúng là $correct.",
                category = "Phân số",
                difficulty = difficulty
            )
        }
    }

    private fun generateGeometryQuestion(id: Int, difficulty: String, random: Random): MathQuestion {
        val width = random.nextInt(5, 15)
        val length = width + random.nextInt(3, 10)

        return if (random.nextBoolean()) {
            // Area of rectangle
            val area = length * width
            val options = generateOptions(area, random).map { "$it cm²" }
            val correct = "$area cm²"

            MathQuestion(
                id = id,
                question = "Một hình chữ nhật có chiều dài là $length cm, chiều rộng là $width cm. Tính diện tích hình chữ nhật đó.",
                options = options,
                correctAnswer = correct,
                explanation = "Công thức tính diện tích hình chữ nhật là:\n  Diện tích = Chiều dài × Chiều rộng\n\nÁp dụng số liệu:\n  $length cm × $width cm = $area cm².\n\nĐáp án đúng là $correct.",
                category = "Hình học",
                difficulty = difficulty
            )
        } else {
            // Perimeter of rectangle
            val perimeter = (length + width) * 2
            val options = generateOptions(perimeter, random).map { "$it cm" }
            val correct = "$perimeter cm"

            MathQuestion(
                id = id,
                question = "Một mảnh vườn hình chữ nhật có chiều dài $length cm và chiều rộng $width cm. Tính chu vi của mảnh vườn đó.",
                options = options,
                correctAnswer = correct,
                explanation = "Công thức tính chu vi hình chữ nhật là:\n  Chu vi = (Chiều dài + Chiều rộng) × 2\n\nÁp dụng số liệu:\n  ($length + $width) × 2 = $perimeter cm.\n\nĐáp án đúng là $correct.",
                category = "Hình học",
                difficulty = difficulty
            )
        }
    }

    private fun generateEquationQuestion(id: Int, difficulty: String, random: Random): MathQuestion {
        val x = random.nextInt(5, 30)
        val a = random.nextInt(3, 15)

        return if (random.nextBoolean()) {
            // x + a = b
            val b = x + a
            val options = generateOptions(x, random)
            val correct = x.toString()

            MathQuestion(
                id = id,
                question = "Hãy tìm giá trị của ẩn số X trong phương trình dưới đây:\n\n  X + $a = $b",
                options = options,
                correctAnswer = correct,
                explanation = "Để tìm X trong phép tính cộng (X + $a = $b), ta lấy tổng trừ đi số hạng đã biết:\n\n  X = $b - $a\n  X = $x\n\nVậy giá trị của X là $x.",
                category = "Tìm ẩn số X",
                difficulty = difficulty
            )
        } else {
            // x - a = b
            val b = x - a
            val options = generateOptions(x, random)
            val correct = x.toString()

            MathQuestion(
                id = id,
                question = "Hãy tìm giá trị của ẩn số X trong phương trình dưới đây:\n\n  X - $a = $b",
                options = options,
                correctAnswer = correct,
                explanation = "Để tìm X trong phép tính trừ (X - $a = $b) đóng vai trò là số bị trừ, ta lấy hiệu cộng với số trừ:\n\n  X = $b + $a\n  X = $x\n\nVậy giá trị của X là $x.",
                category = "Tìm ẩn số X",
                difficulty = difficulty
            )
        }
    }

    private fun generateOptions(correctValue: Int, random: Random): List<String> {
        val options = mutableSetOf<Int>()
        options.add(correctValue)

        while (options.size < 4) {
            val offset = random.nextInt(-10, 10)
            if (offset != 0) {
                val candidate = correctValue + offset
                if (candidate > 0) {
                    options.add(candidate)
                }
            }
        }
        return options.map { it.toString() }.shuffled()
    }
}
