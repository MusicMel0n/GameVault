# Prompt Log

## Prompt 01

- Tool Used: Gemini
- File(s) affected: GameEntity.kt
- Prompt: "Where do i start with the db i need to map out my fields in GameEntity right? how?"
- Output: Starter `GameEntity` data class with fields (`gameID`, `rawgID`, `title`, `platform`, `status`, `rating`, `coverUrl`, `dateAdded`)
- How i used it: Verified the fields against my design document, adapted fields to match my design doc and removed nullable fields as all fields should always be filled in as per my design

## Prompt 02

- Tool Used: Gemini
- File(s) affected: DiscoverScreen.kt
- Prompt: "How do i build the search bar for the discover screen?"
- Output: Code to create and display the search bar composable for the discover screen
- How i used it: Went through the code step by step to ensure understanding and adapted it to my needs

## Prompt 03

- Tool Used: Gemini
- File(s) affected: DiscoverScreen.kt, GameCard.kt
- Prompt: "How do i build a carousel for the trending and top rated games, and should the game box be a seperate composable?"
- Output: Code for the game carousel composable with text for the section heading and lazy row for the carousel and code for a seperate game box composable
- How i used it: Read the code line by line and adapted to my needs, helped me decide on a vital design decision of keeping the composables seperated

## Prompt 04

- Tool Used: Gemini
- File(s) affected: GameVaultBottomBar.kt, BottomNavItem.kt, MainAppScreen.kt
- Prompt: "How do i set up the navigation bar?"
- Output: Code for the BottomNavItem enum class, the navigation component and the main app screen which handles what screen to go to when a tab is pressed
- How i used it: Read through the code and implemented into the app, adapted the code to match my design and icons

## Prompt 05

- Tool Used: Gemini
- File(s) affected: DiscoverScreen.kt
- Prompt: "How to setup functionality where the trending games and top rated sections gets replaced with a lazy grid of games that match search results when something is searched?"
- Output: Code to adapt DiscoverScreen.kt to include this functionality
- How i used it: Implemented the code and adapted for use in my project

## Prompt 06

- Tool Used: Gemini
- File(s) affected: IgdbApi.kt, GameRepository.kt
- Prompt: "How to hook the app into the IGDB Api?"
- Output: Code to setup Retrofit and OkHttp to include the right headers to send a request to the IGDB api and how to write queries and handle them and translate them to the ui model
- How i used it: At first the code given was long and confusing so i stripped the code leaving out unnecessary parts for easier understanding and rewrote pieces line by line to ensure i understand it and so i have the basic setup working

## Prompt 07

- Tool Used: Gemini
- File(s) affected: DiscoverViewModel.kt, DiscoverScreen.kt
- Prompt: "Move trending game fetching out of LaunchedEffect in DiscoverScreen so state survives config changes like screen rotation"
- Output: Code for the view model
- How i used it: The code given was short and simple so i utilized it in my app so the ui can simply just observe the view model for data

## Prompt 08

- Tool Used: Gemini
- File(s) affected: DiscoverViewModel.kt
- Prompt: "How do i show users search results from viewmodel?"
- Output: Code to implement a function which handles a user typing and adds debounce so theres a delay between when the user types and the api request is fired to preserve requests
- How i used it: The code given was short and simple so i utilized it in my app so the ui can simply just observe the view model for data

## Prompt 09

- Tool Used: Gemini
- File(s) affected: LibraryScreen.kt
- Prompt: "Create a horizontal row of pill-shaped status filter chips in Jetpack Compose from LibraryFilters that highlight in purple when selected"
- Output: Code for a lazyRow of filter chips which iterates through the list of filters and colours them according to the one clicked and draws the correct text for each
- How i used it: Implemented in my code and edited it to include a viewModel call for proper filter functionality

## Prompt 10

- Tool Used: Gemini
- File(s) affected: LibraryViewModel.kt
- Prompt: "Implement filter functionality for when a query is typed or a status chip is selected in my existing onLibrarySearch and onStatusChipSelected functions"
- Output: Code for a filterGames function which returns a filtered list of derived from all the current games in the users library and how to implement them in the functions so the uiState is properly updated
- How i used it: At first i found the solution quite confusing but after some digging i ensured i fully understood the code given and implemented it into my viewModel for the library screen

## Prompt 11

- Tool Used: Gemini
- File(s) affected: LibraryScreen.kt
- Prompt: "How to remove game when u swipe the card from the right to left"
- Output: Code for wrapping Card composable in SwipeToDismissBox and keeping track of the dismissState
- How i used it: Implemeted the code with my existing card design, tweaked the dismissState so the threshold is set to 40% of the cards width

## Prompt 12

- Tool Used: Gemini
- File(s) affected: LibraryScreen.kt
- Prompt: "How to navigate to DetailsScreen when card is clicked"
- Output: Code to wire the game cards so when a game is clicked MainAppScreen displays the DetailsScreen and when a back button is clicked it goes back to what the selected screen was
- How i used it: Implemented the code and ensure understanding + edited it to read simpler for me

## Prompt 13

- Tool Used: Gemini
- File(s) affected: DetailsViewModel.kt, GameRepository.kt
- Prompt: "For the details screen how do i retrieve extra details needed from the api then store them in a GameDetailsUiModel and merge status and user rating from the database into the model"
- Output: Code to map API output to new GameDetailsUiModel and collect these values + merge with database values and expose them from the view model
- How i used it: Implemented the code and guided the AI to help produce for the architecture i wanted then added a isInLibrary boolean so i can quickly and easily check if the game user is looking at is in the library to decide what fields to show

## Prompt 14

- Tool Used: Gemini
- File(s) affected: StatsViewModel.kt
- Prompt: "How do i calculate all the data needed for my stats screen?"
- Output: Code to retreieve and format data needed for my stats screen, then store them in uiState
- How i used it: Ensured understanding and edited the code so its simpler for me

## Prompt 15

- Tool Used: Gemini
- File(s) affected: StatsScreen.kt
- Prompt: "How do i create the donut chart for my stats screen?"
- Output: Composable for DonutChart which draws a chart based off of values from viewmodel
- How i used it: Implemented the composable and implemented in the UI


## Prompt 16

- Tool Used: Gemini
- File(s) affected: ShakeDetector.kt
- Prompt: "How to setup a shake detector so i can use it to open a random game from the backlog?"
- Output: ShakeDetector composable which ensures more than one second has passed since the last shake to avoid one shake firing multiple calls and threshold calculation so the shake has to be a certain strength
- How i used it: Implemented the detector and then wired it up in libraryscreen and viewmodel so a random game opens when u shake the phone

## Prompt 17

- Tool Used: Gemini
- File(s) affected: GameRepository.kt, DiscoverViewModel.kt
- Prompt: "How to retrieve similar games of a random game in users library"
- Output: Code to write the API query and implement in view model 
- How i used it: Implemented the code and edited it to how i needed (Added a refresh button and handling games that no longer exist in the users library) and then implemenented it in the UI to display similar games
