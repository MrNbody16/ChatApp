

# Architecture

    We are using Clean Architrecture . inorder to let you understand it i will provide a summery about this architecture. 


    ## Key Concepts of Clean Architecture

        Separation of Concerns: Each layer has a clear responsibility.
        Dependency Rule: Inner layers should not depend on outer layers. Dependencies should point inward.
        Modularity: Code is split into logical modules for maintainability and scalability.


    ## Layers in Clean Architecture

        Presentation Layer:
            Handles UI and user interaction.
            Typically uses ViewModel (Android Jetpack) or Controller for managing UI state.

        Domain Layer (Core Business Logic):
            Contains business rules and use cases.
            Pure Kotlin/Java code without any framework dependencies.

        Data Layer:
            Handles data sources such as APIs, databases, or other storage.
            Implements interfaces defined in the domain layer.



    # Project Structure (Example)

        Here’s a typical directory structure for an Android app using Clean Architecture:

            app/
            ├── presentation/
            │   ├── view/
            │   │   ├── MainActivity.kt
            │   │   ├── fragments/
            │   ├── viewmodel/
            │       ├── 
MainViewModel.kt
            │
            ├── domain/
            │   ├── model/
            │   │   ├── User.kt
            │   ├── usecase/
            │   │   ├── GetUserUseCase.kt
            │   ├── repository/
            │       ├── UserRepository.kt
            │
            ├── data/
            │   ├── repository/
            │   │   ├── UserRepositoryImpl.kt
            │   ├── datasource/
            │   │   ├── remote/
            │   │   │   ├── ApiService.kt
            │   │   ├── local/
            │   │       ├── UserDao.kt
            │   ├── model/
            │       ├── UserEntity.kt
            │
            
