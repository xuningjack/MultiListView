# MultiListView

多级联动分类。一级目录按拼音首字母排序，右侧字母条可以定位；点选后向右展开二级或三级列表，选到末级时提示完整路径。

界面用 Kotlin 和 Jetpack Compose 写成，数据仍是原来的分类示例。

## 运行界面

| 按住右侧字母，列表定位到对应分组 | 点选一级目录，展开它自己的二级列表 | 点选二级目录，展开三级列表 | 点选末级后提示完整路径 |
| --- | --- | --- | --- |
| ![按住字母定位](images/letter-index.png) | ![展开二级目录](images/level-two.png) | ![展开三级目录](images/level-three.png) | ![选中结果](images/selected.png) |

顶部可以在「二级」和「三级」之间切换。二级模式下，点选二级项即结束并提示路径，不再展开第三列。

## 兼容范围

2026 年 10 月到 11 月的公开分布里，活跃设备主要集中在 Android 11 到 Android 17。Android 7 到 Android 10 仍在长尾里，Android 5 和 Android 6 已经不是主流。

| 配置 | 版本 | 原因 |
| --- | --- | --- |
| minSdk | 24（Android 7.0） | 覆盖仍在使用的主流原生设备。Compose、边到边显示和 ICU 都从这个版本起可用 |
| targetSdk | 37（Android 17） | 跟上当前系统行为。2026 年 8 月 31 日起新应用要求 targetSdk 36 或更高，37 满足该要求 |
| compileSdk | 37.2 | 与当前 AndroidX、Compose BOM 2026.12 要求的编译平台一致 |

应用已在 Android 17（API 37）模拟器上跑通：字母定位、二级展开、三级展开、末级路径提示，以及切回二级后不再出现第三列。

## 架构

界面只根据状态绘制。目录是一棵树，子列表挂在自己的父节点上，所以一级目录按拼音重排后，不会再串到别的组。

```mermaid
flowchart TB
    screen[LinkageScreen]
    bar[AlphabetSideBar]
    vm[LinkageViewModel]
    catalog[SampleCatalog]
    pinyin[PinyinIndexer]
    node[CatalogNode]
    sort[SortOrder]

    screen --> vm
    bar --> vm
    vm --> catalog
    vm --> sort
    catalog --> pinyin
    catalog --> node
    sort --> node
```

| 包 | 职责 |
| --- | --- |
| `domain` | `CatalogNode`、二级/三级枚举、首字母比较、一级列表的分组行。不依赖 Android |
| `data` | 示例分类，以及 GB2312 拼音表。表里没有的字再用系统 ICU 转写 |
| `ui` | `LinkageViewModel` 保存选中项、展开层级和滚动目标。Compose 负责三列列表、字母条和结果提示 |

交互规则：

1. 一级目录按首字母排序，`#` 放在最后。同一字母内保持原来的先后。
2. 按住右侧 A–Z / `#`，第一列滚到该分组，并显示当前字母。
3. 点一级，展开该节点的子列表。点二级时，三级模式继续展开，二级模式直接提示路径。
4. 点三级，提示「一级 / 二级 / 三级」。

旧实现里有三处会让联动对不上，这次一并改掉了：排序后的位置被拿去当下标，点进了另一组数据；三级列表在循环里反复覆盖，最后停在错误的一组上；选中色靠 `getChildAt` 涂在屏幕上的子 View 上，滚出屏幕就丢。现在选中态在 ViewModel 里，子节点跟着父节点走。

## 构建

需要 JDK 17 和 Android SDK Platform 37.2。

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

用 Android Studio 打开工程目录即可运行。
