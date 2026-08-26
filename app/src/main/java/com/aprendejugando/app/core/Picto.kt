package com.aprendejugando.app.core

enum class Picto(val emoji: String, val es: String, val en: String) {
    // Animals
    CAT("🐱", "Gato", "Cat"),
    DOG("🐶", "Perro", "Dog"),
    RABBIT("🐰", "Conejo", "Rabbit"),
    BEAR("🐻", "Oso", "Bear"),
    BIRD("🐦", "Pájaro", "Bird"),
    FISH("🐟", "Pez", "Fish"),
    BUTTERFLY("🦋", "Mariposa", "Butterfly"),
    FROG("🐸", "Rana", "Frog"),
    TURTLE("🐢", "Tortuga", "Turtle"),
    HORSE("🐴", "Caballo", "Horse"),
    // Food
    APPLE("🍎", "Manzana", "Apple"),
    BANANA("🍌", "Plátano", "Banana"),
    CARROT("🥕", "Zanahoria", "Carrot"),
    BREAD("🍞", "Pan", "Bread"),
    MILK("🥛", "Leche", "Milk"),
    CHEESE("🧀", "Queso", "Cheese"),
    EGG("🥚", "Huevo", "Egg"),
    GRAPES("🍇", "Uvas", "Grapes"),
    STRAWBERRY("🍓", "Fresa", "Strawberry"),
    WATERMELON("🍉", "Sandía", "Watermelon"),
    // Body
    HAND("👋", "Mano", "Hand"),
    EYE("👁", "Ojo", "Eye"),
    MOUTH("👄", "Boca", "Mouth"),
    EAR("👂", "Oreja", "Ear"),
    NOSE("👃", "Nariz", "Nose"),
    LEG("🦵", "Pierna", "Leg"),
    FOOT("🦶", "Pie", "Foot"),
    ARM("💪", "Brazo", "Arm"),
    HEART("❤️", "Corazón", "Heart"),
    BRAIN("🧠", "Cerebro", "Brain"),
    // Actions
    BATHE("🛁", "Bañarse", "Bathe"),
    BRUSH_TEETH("🦷", "Cepillarse", "Brush teeth"),
    GET_DRESSED("👕", "Vestirse", "Get dressed"),
    EAT("🍽", "Comer", "Eat"),
    SLEEP("💤", "Dormir", "Sleep"),
    READ("📖", "Leer", "Read"),
    PAINT("🎨", "Pintar", "Paint"),
    RUN("🏃", "Correr", "Run"),
    SING("🎵", "Cantar", "Sing"),
    PLAY("🧩", "Jugar", "Play"),
    // Emotions
    HAPPY("😊", "Feliz", "Happy"),
    SAD("😢", "Triste", "Sad"),
    ANGRY("😠", "Enojado", "Angry"),
    SURPRISED("😮", "Sorprendido", "Surprised"),
    SCARED("😨", "Asustado", "Scared"),
    TIRED("😴", "Cansado", "Tired"),
    THINKING("🤔", "Pensando", "Thinking"),
    COOL("😎", "Genial", "Cool"),
    HUGGING("🤗", "Abrazando", "Hugging"),
    LAUGHING("😄", "Riendo", "Laughing"),
    // Objects
    HOUSE("🏠", "Casa", "House"),
    CAR("🚗", "Coche", "Car"),
    BALL("⚽", "Pelota", "Ball"),
    BOOK("📚", "Libro", "Book"),
    BACKPACK("🎒", "Mochila", "Backpack"),
    PENCIL("✏️", "Lápiz", "Pencil"),
    BALLOON("🎈", "Globo", "Balloon"),
    TEDDY("🧸", "Peluche", "Stuffed animal"),
    BICYCLE("🚲", "Bicicleta", "Bicycle"),
    SLIDE("🛝", "Tobogán", "Slide"),
    SOCKS("🧦", "Calcetines", "Socks"),
    // Colors
    RED("🔴", "Rojo", "Red"),
    BLUE("🔵", "Azul", "Blue"),
    GREEN("🟢", "Verde", "Green"),
    YELLOW("🟡", "Amarillo", "Yellow"),
    ORANGE("🟠", "Naranja", "Orange"),
    PURPLE("🟣", "Morado", "Purple"),
    BLACK("⚫", "Negro", "Black"),
    WHITE("⚪", "Blanco", "White"),
    BROWN("🟤", "Marrón", "Brown"),
    PINK("🩷", "Rosa", "Pink"),
    // Extras
    STAR("⭐", "Estrella", "Star"),
    SUN("☀️", "Sol", "Sun"),
    MOON("🌙", "Luna", "Moon"),
    TREE("🌳", "Árbol", "Tree"),
    FLOWER("🌸", "Flor", "Flower"),
    TOILET("🚽", "Inodoro", "Toilet"),
    PAPER("🧻", "Papel", "Paper"),
    WATER("💧", "Agua", "Water"),
    SOAP("🧼", "Jabón", "Soap"),
    TOWEL("🧴", "Toalla", "Towel"),
    SHOE("👟", "Zapato", "Shoe"),
    CLOTHES("👕", "Ropa", "Clothes"),
    GATE("🚪", "Puerta", "Door"),
    PLATE("🍽", "Plato", "Plate"),
    SPOON("🥄", "Cuchara", "Spoon"),
    CUP("🥤", "Vaso", "Cup"),
    CLOCK("⏰", "Reloj", "Clock"),
    NUM_1("1️⃣", "Uno", "One"),
    NUM_2("2️⃣", "Dos", "Two"),
    NUM_3("3️⃣", "Tres", "Three"),
    NUM_4("4️⃣", "Cuatro", "Four"),
    NUM_5("5️⃣", "Cinco", "Five"),
    NUM_6("6️⃣", "Seis", "Six"),
    NUM_7("7️⃣", "Siete", "Seven"),
    NUM_8("8️⃣", "Ocho", "Eight"),
    NUM_9("9️⃣", "Nueve", "Nine"),
    NUM_0("0️⃣", "Cero", "Zero");

    fun label(lang: String): String = if (lang == "en") en else es
}

data class VocabItem(val picto: Picto, val category: String)

enum class VocabCategory(val es: String, val en: String, val icon: Picto) {
    ANIMALS("Animales", "Animals", Picto.CAT),
    FOOD("Comida", "Food", Picto.APPLE),
    BODY("Cuerpo", "Body", Picto.HAND),
    ACTIONS("Acciones", "Actions", Picto.PLAY),
    EMOTIONS("Emociones", "Emotions", Picto.HAPPY),
    OBJECTS("Objetos", "Objects", Picto.BALL),
    COLORS("Colores", "Colors", Picto.RED)
}

data class RoutineStep(val picto: Picto)

data class Routine(
    val id: String,
    val picto: Picto,
    val esTitle: String,
    val enTitle: String,
    val steps: List<RoutineStep>
) {
    fun title(lang: String) = if (lang == "en") enTitle else esTitle
}

object VocabData {
    private val items = listOf(
        VocabItem(Picto.CAT, "animals"), VocabItem(Picto.DOG, "animals"),
        VocabItem(Picto.RABBIT, "animals"), VocabItem(Picto.BEAR, "animals"),
        VocabItem(Picto.BIRD, "animals"), VocabItem(Picto.FISH, "animals"),
        VocabItem(Picto.BUTTERFLY, "animals"), VocabItem(Picto.FROG, "animals"),
        VocabItem(Picto.TURTLE, "animals"), VocabItem(Picto.HORSE, "animals"),
        VocabItem(Picto.APPLE, "food"), VocabItem(Picto.BANANA, "food"),
        VocabItem(Picto.CARROT, "food"), VocabItem(Picto.BREAD, "food"),
        VocabItem(Picto.MILK, "food"), VocabItem(Picto.CHEESE, "food"),
        VocabItem(Picto.EGG, "food"), VocabItem(Picto.GRAPES, "food"),
        VocabItem(Picto.STRAWBERRY, "food"), VocabItem(Picto.WATERMELON, "food"),
        VocabItem(Picto.HAND, "body"), VocabItem(Picto.EYE, "body"),
        VocabItem(Picto.MOUTH, "body"), VocabItem(Picto.EAR, "body"),
        VocabItem(Picto.NOSE, "body"), VocabItem(Picto.LEG, "body"),
        VocabItem(Picto.FOOT, "body"), VocabItem(Picto.ARM, "body"),
        VocabItem(Picto.HEART, "body"), VocabItem(Picto.BRAIN, "body"),
        VocabItem(Picto.BATHE, "actions"), VocabItem(Picto.BRUSH_TEETH, "actions"),
        VocabItem(Picto.GET_DRESSED, "actions"), VocabItem(Picto.EAT, "actions"),
        VocabItem(Picto.SLEEP, "actions"), VocabItem(Picto.READ, "actions"),
        VocabItem(Picto.PAINT, "actions"), VocabItem(Picto.RUN, "actions"),
        VocabItem(Picto.SING, "actions"), VocabItem(Picto.PLAY, "actions"),
        VocabItem(Picto.HAPPY, "emotions"), VocabItem(Picto.SAD, "emotions"),
        VocabItem(Picto.ANGRY, "emotions"), VocabItem(Picto.SURPRISED, "emotions"),
        VocabItem(Picto.SCARED, "emotions"), VocabItem(Picto.TIRED, "emotions"),
        VocabItem(Picto.THINKING, "emotions"), VocabItem(Picto.COOL, "emotions"),
        VocabItem(Picto.HUGGING, "emotions"), VocabItem(Picto.LAUGHING, "emotions"),
        VocabItem(Picto.HOUSE, "objects"), VocabItem(Picto.CAR, "objects"),
        VocabItem(Picto.BALL, "objects"), VocabItem(Picto.BOOK, "objects"),
        VocabItem(Picto.BACKPACK, "objects"), VocabItem(Picto.PENCIL, "objects"),
        VocabItem(Picto.BALLOON, "objects"), VocabItem(Picto.TEDDY, "objects"),
        VocabItem(Picto.BICYCLE, "objects"), VocabItem(Picto.SLIDE, "objects"),
        VocabItem(Picto.RED, "colors"), VocabItem(Picto.BLUE, "colors"),
        VocabItem(Picto.GREEN, "colors"), VocabItem(Picto.YELLOW, "colors"),
        VocabItem(Picto.ORANGE, "colors"), VocabItem(Picto.PURPLE, "colors"),
        VocabItem(Picto.BLACK, "colors"), VocabItem(Picto.WHITE, "colors"),
        VocabItem(Picto.BROWN, "colors"), VocabItem(Picto.PINK, "colors")
    )

    fun forCategory(cat: String): List<VocabItem> = items.filter { it.category == cat }

    val routines = listOf(
        Routine(
            "bathroom", Picto.TOILET, "Ir al baño", "Go to bathroom",
            listOf(
                RoutineStep(Picto.TOILET), RoutineStep(Picto.HAND),
                RoutineStep(Picto.PAPER), RoutineStep(Picto.WATER),
                RoutineStep(Picto.SOAP), RoutineStep(Picto.TOWEL)
            )
        ),
        Routine(
            "wash_hands", Picto.SOAP, "Lavarse las manos", "Wash hands",
            listOf(
                RoutineStep(Picto.WATER), RoutineStep(Picto.SOAP),
                RoutineStep(Picto.HAND), RoutineStep(Picto.TOWEL)
            )
        ),
        Routine(
            "brush_teeth", Picto.BRUSH_TEETH, "Lavarse los dientes", "Brush teeth",
            listOf(
                RoutineStep(Picto.BRUSH_TEETH), RoutineStep(Picto.WATER),
                RoutineStep(Picto.TOWEL)
            )
        ),
        Routine(
            "get_dressed", Picto.CLOTHES, "Vestirse", "Get dressed",
            listOf(
                RoutineStep(Picto.CLOTHES), RoutineStep(Picto.SOCKS),
                RoutineStep(Picto.SHOE)
            )
        ),
        Routine(
            "bedtime", Picto.SLEEP, "Hora de dormir", "Bedtime",
            listOf(
                RoutineStep(Picto.BRUSH_TEETH), RoutineStep(Picto.CLOTHES),
                RoutineStep(Picto.BOOK), RoutineStep(Picto.SLEEP)
            )
        ),
        Routine(
            "come_home", Picto.HOUSE, "Volver a casa", "Come home",
            listOf(
                RoutineStep(Picto.GATE), RoutineStep(Picto.SHOE),
                RoutineStep(Picto.SOAP), RoutineStep(Picto.CUP)
            )
        ),
        Routine(
            "breakfast", Picto.BREAD, "Desayunar", "Breakfast",
            listOf(
                RoutineStep(Picto.SOAP), RoutineStep(Picto.PLATE),
                RoutineStep(Picto.BREAD), RoutineStep(Picto.CUP),
                RoutineStep(Picto.TOWEL)
            )
        ),
        Routine(
            "playtime", Picto.PLAY, "Hora de jugar", "Play time",
            listOf(
                RoutineStep(Picto.BALL), RoutineStep(Picto.TEDDY),
                RoutineStep(Picto.BOOK), RoutineStep(Picto.BALLOON)
            )
        )
    )

    val emotionPictos = listOf(
        Picto.HAPPY, Picto.SAD, Picto.ANGRY, Picto.SURPRISED,
        Picto.SCARED, Picto.TIRED, Picto.THINKING, Picto.COOL
    )

    val numberPictos = listOf(
        Picto.NUM_1, Picto.NUM_2, Picto.NUM_3, Picto.NUM_4, Picto.NUM_5,
        Picto.NUM_6, Picto.NUM_7, Picto.NUM_8, Picto.NUM_9, Picto.NUM_0
    )

    fun randomCountItems(count: Int): List<Picto> {
        val pool = listOf(
            Picto.APPLE, Picto.BANANA, Picto.BALL, Picto.FISH,
            Picto.STAR, Picto.FLOWER, Picto.BIRD, Picto.BUTTERFLY,
            Picto.FROG, Picto.EGG
        )
        return pool.shuffled().take(count)
    }
}
