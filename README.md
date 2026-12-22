# Recipe Scroll

Client-side Fabric mod for Minecraft 26.3. Needs Fabric Loader 0.19.5+ and Fabric API.

| Control | What it does |
| --- | --- |
| **R** in the world | Opens your inventory with the recipe search ready to type in |
| **R** or **Ctrl+F** in a screen with a recipe book | Opens the book if it is closed and selects the search text |
| Wheel over the recipe book panel | Next / previous page |
| Wheel over the tabs | Next / previous tab |

R can be changed under Options > Controls > Key Binds > Inventory. It does nothing from the world in Creative,
because the Creative inventory has no recipe book.

## Building

Needs JDK 25. Run `./gradlew build` (`gradlew.bat build` on Windows); the jar appears in `build/libs`.
`./gradlew runClient` starts a test game. Pushing to GitHub also builds it through the included workflow.
