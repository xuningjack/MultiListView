package com.example.multilistview.data

import com.example.multilistview.domain.CatalogNode
import com.example.multilistview.domain.sortedForFirstColumn

/**
 * Categories keep their own children. Sorting the first column by pinyin cannot
 * point a row at another group's list. Third-level labels replace the old
 * generated index placeholders.
 */
object SampleCatalog {
    private val thirdTags = listOf("人气榜", "距离优先", "好评优先", "新店")

    private val firstNames = listOf(
        "全部频道",
        "好吃的",
        "Fun",
        "Shopping",
        "WineShop",
        "Beauty",
        "Sport",
        "Marry",
        "Child",
        "Car",
        "Service",
    )

    private val secondGroups = listOf(
        listOf("本帮江浙菜", "咖啡厅", "综合商场", "食品茶酒", "化妆品", "运动户外"),
        listOf(
            "全部好吃的", "本帮江浙菜", "川菜", "粤菜", "湘菜", "东北菜", "台湾菜", "新疆/清真",
            "素菜", "火锅", "自助餐", "小吃快餐", "日本", "韩国料理", "东南亚菜", "西餐", "面包甜点", "其他",
        ),
        listOf(
            "全部Fun", "咖啡厅", "酒吧", "茶馆", "KTV", "电影院", "游乐游艺", "公园", "景点/郊游",
            "洗浴", "足浴按摩", "文化艺术", "DIY手工坊", "桌球馆", "桌面游戏", "更多Fun",
        ),
        listOf(
            "全部Shopping", "综合商场", "服饰鞋包", "运动户外", "珠宝饰品", "化妆品", "数码家电",
            "ChildShopping", "家居建材", "书店", "眼镜店", "特色集市", "更多Shopping场所",
            "食品茶酒", "超市/便利店", "药店",
        ),
        listOf("食品茶酒", "酒吧", "茶馆", "咖啡厅"),
        listOf("化妆品", "珠宝饰品", "洗浴", "足浴按摩"),
        listOf("运动户外", "桌球馆", "游乐游艺", "公园"),
        listOf("珠宝饰品", "文化艺术", "公园", "景点/郊游"),
        listOf("ChildShopping", "游乐游艺", "公园", "景点/郊游"),
        listOf("综合商场", "超市/便利店", "药店"),
        listOf("洗浴", "足浴按摩", "药店", "文化艺术"),
    )

    fun load(): List<CatalogNode> {
        require(firstNames.size == secondGroups.size) {
            "First column and second column groups must stay aligned."
        }
        return firstNames.mapIndexed { firstIndex, firstName ->
            val children = secondGroups[firstIndex].mapIndexed { secondIndex, secondName ->
                val third = thirdTags.mapIndexed { thirdIndex, tag ->
                    CatalogNode(
                        id = "$firstIndex-$secondIndex-$thirdIndex",
                        name = tag,
                        sortLetter = "#",
                    )
                }
                CatalogNode(
                    id = "$firstIndex-$secondIndex",
                    name = secondName,
                    sortLetter = PinyinIndexer.letterOf(secondName),
                    children = third,
                )
            }
            CatalogNode(
                id = firstIndex.toString(),
                name = firstName,
                sortLetter = PinyinIndexer.letterOf(firstName),
                children = children,
            )
        }.sortedForFirstColumn()
    }
}
