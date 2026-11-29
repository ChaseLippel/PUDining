# PUDining

A Java command-line tool that checks every Purdue dining court's menu for your favorite foods and tells you where to eat today.

## The Problem

The Purdue Dining app is hard to navigate and check through every single dining court. I often just skip out on dining courts because it takes too long to check if they have what I want and just get fast food. What I want to fix is to create a program that loads and goes through an entire txt file full of my favorite dining court foods. Then it outputs what dining court has what and which one has the most matches.

## How It Works

- Loads Favorites.txt and makes every line into an item in a list
- Uses the Purdue API and gets every single dining court menu
- Converts the menu into an object that can be scanned through
- Compares the two and prints the matches and what dining court has the most matches

![System Diagram](docs/system-diagram.png)

The full feature breakdown is in the [Eisenhower Matrix](docs/eisenhower-matrix.pdf).

## Tech Stack

- **Language:** Java 21+
- **Build tool:** Maven
- **HTTP requests:** `java.net.http.HttpClient`
- **Parsing:** Gson
- **Dates:** `java.time.LocalDate`
- **Reading files:** `BufferedReader` and `FileReader`
- **Data storage:** `Favorites.txt` (plain text, one favorite food per line)
- **Data source:** [Purdue Dining API](https://api.hfs.purdue.edu/menus/v2/locations/) — free and public, no API key needed
- **Version control:** Git and GitHub
- **IDE:** IntelliJ IDEA

## Project Structure

```
PUDining/
├── docs/
│   ├── eisenhower-matrix.pdf    Feature planning (MVP vs. later vs. cut)
│   ├── system-diagram.png       Flowchart of how the program works
│   └── system-diagram.drawio    Editable source for the diagram
├── src/main/java/com/chaselippel/
│   ├── Main.java                Fetches menus, matches favorites, picks the best court
│   ├── Menu.java                Data classes that Gson fills in
│   ├── Meal.java                  from the API's JSON response
│   ├── Station.java
│   └── Item.java
├── Favorites.txt                Your favorite foods, one per line
├── pom.xml                      Maven build file (Java version + Gson)
└── README.md
```

## Setup

You need **JDK 21 or newer** and **Maven** (or just IntelliJ IDEA, which comes with Maven).

1. Clone the repo:
   ```
   git clone https://github.com/ChaseLippel/PUDining.git
   cd PUDining
   ```
2. Open `Favorites.txt` and put one food per line. Names need to match how they show up on the dining court menu (capitalization doesn't matter).
3. Run it from the project folder so it can find `Favorites.txt`:
   - **IntelliJ:** open the folder as a Maven project and run `Main`.
   - **Terminal:**
     ```
     mvn compile exec:java -Dexec.mainClass=com.chaselippel.Main
     ```
When it starts, it shows a menu with options 1–5:

- **1** checks the dining courts using your current favorites
- **2** adds a favorite
- **3** removes a favorite
- **4** shows your favorites list
- **5** quits the program

### Example

`Favorites.txt`:
```
Welcome to the Purdue Dining Favorite Finder!
1. Scan dining halls for favorites
2. Add a favorite
3. Remove a favorite
4. Show favorites
5. Quit
4
1: Chicken Alfredo Pizza
2: Chicken Bacon Ranch Pizza
3: Buffalo Chicken Pizza
4: Mashed Potatoes
5: Rotini
1. Scan dining halls for favorites
2. Add a favorite
3. Remove a favorite
4. Show favorites
5. Quit
2
What food do you want to add?: 
Broccoli
Added: Broccoli
1. Scan dining halls for favorites
2. Add a favorite
3. Remove a favorite
4. Show favorites
5. Quit
4
1: Chicken Alfredo Pizza
2: Chicken Bacon Ranch Pizza
3: Buffalo Chicken Pizza
4: Mashed Potatoes
5: Rotini
6: Broccoli
1. Scan dining halls for favorites
2. Add a favorite
3. Remove a favorite
4. Show favorites
5. Quit
3
What food do you want to remove?: 
Broccoli
Removed: Broccoli
1. Scan dining halls for favorites
2. Add a favorite
3. Remove a favorite
4. Show favorites
5. Quit
1
No favorites at Ford today.
Found favorite at Wiley: Rotini
No favorites at Hillenbrand today.
No favorites at Windsor today.
No favorites at Earhart today.
Go to Wiley today it has 1 favorite.
1. Scan dining halls for favorites
2. Add a favorite
3. Remove a favorite
4. Show favorites
5. Quit
5
Goodbye!
```

Output:
```
No favorites at Ford today.
Found favorite at Wiley: Rotini
No favorites at Hillenbrand today.
No favorites at Windsor today.
No favorites at Earhart today.
Go to Wiley today it has 1 favorite.
```

## Roadmap

**MVP (done):**

- [x] Set up GitHub repo and Maven project
- [x] Fetch a single dining court's menu from the Purdue Dining API
- [x] Parse the menu JSON into Java classes with Gson
- [x] Load favorite foods from `Favorites.txt`
- [x] Match favorites against the menu (ignoring case and duplicates)
- [x] Check all five dining courts
- [x] Recommend the best court and handle errors (missing file, empty file, no network)

**Planned (from the "Schedule" quadrant):**

- [ ] Show which meal each favorite is served at and where
- [ ] Check the whole week, not just today, to make a plan
- [x] Add or remove favorites easily with commands
- [ ] Filter by dietary options like vegan or vegetarian
- [ ] Cache each day's menu so it isn't calling the API every time
- [ ] Write JUnit tests for the logic

## Demo

*Video walkthrough coming soon.*

## Author

Chase Lippel — [@ChaseLippel](https://github.com/ChaseLippel)
