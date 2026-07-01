# 🎓 Smart GPA

A modern Android application that accurately calculates **GPA** and **CGPA** while supporting multiple university grading systems, relative grading algorithms, and customizable grading policies.

Unlike traditional GPA calculators, **Smart GPA** is built with an extensible architecture that allows different universities to use their own grading policies without changing the application's core logic.

---

## ✨ Features

### 📊 GPA Calculator

* Calculate Semester GPA (SGPA)
* Calculate Cumulative GPA (CGPA)
* Credit-hour based calculations
* Instant GPA updates

### 🏫 Multiple University Support

Supports different grading systems for universities such as:

* NUML
* COMSATS
* BZU (IMS)
* Riphah
* Additional universities can be added easily.

### 📈 Multiple Grading Policies

Smart GPA supports several grading strategies:

* **Relative Grading**

  * Uses Z-score based evaluation
  * Mean & Standard Deviation support

* **Proportional Grading**

  * Dynamic interpolation between grade ranges

* **Percentage Based Grading**

  * Fixed grading rules
  * Fully customizable

### ⚙️ Custom Grade Scale

Create your own grading scale by defining:

* Grade ranges
* Grade points
* University-specific policies

### 📚 Academic History

* Save previous GPA calculations
* View historical results
* Reuse previous semester data

### 📋 Grade Breakdown

Detailed breakdown showing:

* Individual course grades
* Grade points
* Credit hours
* Overall contribution to GPA

### 🎨 Modern Android UI

* Material Design interface
* Responsive layouts
* Clean and intuitive navigation

---

# 🏗️ Software Design

One of the main goals of Smart GPA was to build a calculator that is maintainable and easy to extend.

### Strategy Pattern

Different grading algorithms are implemented through a common interface.

```text
GradePolicy
    │
    ├── RelativePolicy
    ├── ProportionalPolicy
    └── PercentagePolicy
```

This allows new grading systems to be added without modifying existing code.

---

### Factory Pattern

Universities are created through a dedicated factory.

```text
UniversityFactory
        │
        ├── NUML
        ├── COMSATS
        ├── BZU
        └── Riphah
```

Each university automatically receives its own grading policy.

---

# 📱 Technologies Used

* Java
* Android Studio
* Material Components
* RecyclerView
* SharedPreferences
* JSON
* Gradle

---

# 📂 Project Structure

```text
app/
 ├── src/
 │    ├── main/
 │    │     ├── java/
 │    │     │      ├── MainActivity
 │    │     │      ├── CgpaActivity
 │    │     │      ├── GradePolicy
 │    │     │      ├── RelativePolicy
 │    │     │      ├── ProportionalPolicy
 │    │     │      ├── PercentagePolicy
 │    │     │      ├── University
 │    │     │      └── UniversityFactory
 │    │     └── res/
 │    └── androidTest/
 └── build.gradle.kts
```

---

# 🚀 Getting Started

Clone the repository:

```bash
git clone https://github.com/hanzala-c1/Smart-GPA.git
```

Open the project in Android Studio.

Build and run the application on an Android device or emulator.

---

# 📸 Screenshots

Add screenshots here.

Example:

* Home Screen
* GPA Calculator
* CGPA Calculator
* Relative Grading
* Grade Breakdown
* History

---

# 🔮 Future Improvements

* Export GPA reports as PDF
* Cloud backup
* Dark mode improvements
* More university grading systems
* Performance analytics
* Semester planning
* Academic progress graphs

---

# 🤝 Contributing

Contributions, ideas, and bug reports are always welcome.

Feel free to fork the repository and submit a pull request.

---

# 📄 License

This project is released under the MIT License.

---

# 👨‍💻 Developer

**Hanzala **
**    &**

**Affaan**

If you found this project useful, consider giving it a ⭐ on GitHub.
