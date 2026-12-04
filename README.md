# Secure Password Manager 🔐

A console-based password manager developed using Core Java. It allows users to securely store, view, search, update, and delete website credentials.

## Features

- Master password authentication
- Secure password storage using encryption
- Add new credentials
- View saved credentials
- Search credentials by website
- Update existing credentials
- Delete credentials
- Change master password
- Backup and restore stored credentials
- File handling for persistent storage

## Technologies Used

- Java
- Core Java
- Java Collections Framework
- File Handling
- Java Cryptography APIs
- Eclipse IDE

## Project Structure

```text
SecurePasswordManager/
│
├── src/
│   └── passwordmanager/
│       ├── Main.java
│       ├── PasswordManager.java
│       ├── Authentication.java
│       ├── EncryptionUtil.java
│       ├── FileHandler.java
│       └── Credential.java
│
├── data/
│   └── (Generated automatically at runtime)
│
├── .gitignore
└── README.md
```

## How to Run

1. Clone or download this repository.
2. Open Eclipse IDE.
3. Import the project as an existing Java project.
4. Open `Main.java`.
5. Run the program.
6. Set up your master password on first use.
7. Log in to access the password manager.

## How It Works

- The master password is authenticated using a salted password hash.
- Website credentials are stored in an encrypted file.
- File handling is used to save and retrieve credential data.
- Users can change their master password.
- Backup and restore functionality allows users to recover an earlier saved vault.

## Security Note

This is an educational portfolio project demonstrating Java programming, file handling, authentication, and cryptography concepts.
It is not intended to replace a professionally audited password manager. Do not use real or sensitive passwords for demonstrations.

**Important:** The `data/` directory contains personal vault and authentication files. Do not upload it to GitHub.

## Author

**Mrudula Mirge**

B.Tech Computer Science Engineering | Java Developer