
enum class Rarity {
    COMMON, RARE, LEGENDARY
}

sealed class Item

data class Ingredient(
    val name: String,
    val rarity: Rarity
) : Item()

data class Equipment(
    val name: String,
    val durability: Int,
    val defense: Int,
    val attack: Int
) : Item()

data class Potion(
    val name: String,
    val effect: String
) : Item()

data class Recipe(
    val ingredients: Map<Ingredient, Int>,
    val result: Item
)

class Inventory {
    private val items = mutableListOf<Item>()

    operator fun plusAssign(item: Item) {
        items.add(item)
    }

    operator fun minusAssign(item: Item) {
        items.remove(item)
    }

    fun getItems(): List<Item> = items.toList()

    fun printInventory() {
        println("=== INVENTORY ===")
        if (items.isEmpty()) {
            println("Inventory is empty")
        } else {
            items.forEach { println(it) }
        }
    }
}

class CraftingTable {
    fun craft(
        ingredients: List<Item>,
        recipe: Recipe
    ): Item? {
        val available = mutableMapOf<Ingredient, Int>()

        for (item in ingredients) {
            if (item is Ingredient) {
                available[item] = (available[item] ?: 0) + 1
            }
        }

        for ((ingredient, amount) in recipe.ingredients) {
            if ((available[ingredient] ?: 0) < amount) {
                println("Not enough ${ingredient.name}")
                return null
            }
        }

        val requiredTotal = recipe.ingredients.values.sum()

        if (available.values.sum() != requiredTotal) {
            println("Incorrect ingredients")
            return null
        }

        println("Crafting successful!")
        return recipe.result
    }
}

fun main() {
    val wood = Ingredient("Wood", Rarity.COMMON)
    val iron = Ingredient("Iron", Rarity.RARE)
    val crystal = Ingredient("Magic Crystal", Rarity.LEGENDARY)

    val sword = Equipment(
        name = "Magic Sword",
        durability = 100,
        defense = 5,
        attack = 50
    )

    val healingPotion = Potion(
        name = "Healing Potion",
        effect = "Restores health"
    )

    val swordRecipe = Recipe(
        ingredients = mapOf(
            wood to 1,
            iron to 2
        ),
        result = sword
    )

    val potionRecipe = Recipe(
        ingredients = mapOf(
            crystal to 1,
            wood to 1
        ),
        result = healingPotion
    )

    val inventory = Inventory()
    val craftingTable = CraftingTable()

    inventory += wood
    inventory += iron
    inventory += iron
    inventory += crystal
    inventory += wood

    inventory.printInventory()

    println("\n=== CRAFTING SWORD ===")

    val swordIngredients = listOf(wood, iron, iron)
    val craftedSword = craftingTable.craft(
        swordIngredients,
        swordRecipe
    )

    if (craftedSword != null) {
        inventory += craftedSword
    }

    println("\n=== CRAFTING POTION ===")

    val potionIngredients = listOf(crystal, wood)
    val craftedPotion = craftingTable.craft(
        potionIngredients,
        potionRecipe
    )

    if (craftedPotion != null) {
        inventory += craftedPotion
    }

    println()
    inventory.printInventory()

    inventory -= wood

    println("\n=== AFTER REMOVING WOOD ===")
    inventory.printInventory()
}
