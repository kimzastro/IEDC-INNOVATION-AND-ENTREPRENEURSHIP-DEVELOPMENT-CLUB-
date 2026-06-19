package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.Material
import com.example.data.repository.MaterialRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MaterialRepository
    
    // Global dark mode setting
    private val _isDarkMode = MutableStateFlow(true)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    // Search query for global / branch search
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    // Currently selected tag filter
    private val _selectedTag = MutableStateFlow<String?>(null)
    val selectedTag: StateFlow<String?> = _selectedTag.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = MaterialRepository(database.materialDao())
        
        // Ensure prepopulation is loaded asynchronously
        viewModelScope.launch(Dispatchers.IO) {
            checkAndPrepopulateData()
        }
    }

    // Expose all materials
    val allMaterials: StateFlow<List<Material>> = repository.allMaterials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Expose bookmarked materials
    val bookmarkedMaterials: StateFlow<List<Material>> = repository.bookmarkedMaterials
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search results flow
    val searchResults: StateFlow<List<Material>> = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.allMaterials
            } else {
                repository.searchMaterials(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered materials by branch & semester
    fun getMaterialsForBranchAndSemester(branchId: String, semester: Int): Flow<List<Material>> {
        return repository.getMaterialsByBranchAndSemester(branchId, semester)
    }

    // Toggle dark mode
    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    // Search input
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTag(tag: String?) {
        _selectedTag.value = tag
    }

    // Bookmarks management
    fun toggleBookmark(id: Int, isBookmarked: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleBookmark(id, isBookmarked)
        }
    }

    // Database Actions (Admin Panel)
    fun addMaterial(
        title: String,
        description: String,
        branchId: String,
        semester: Int,
        category: String,
        tags: String,
        content: String,
        pdfPath: String? = null
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val material = Material(
                title = title,
                description = description,
                branchId = branchId,
                semester = semester,
                category = category,
                tags = tags,
                content = content,
                pdfPath = pdfPath
            )
            repository.insertMaterial(material)
        }
    }

    fun deleteMaterial(material: Material) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteMaterial(material)
        }
    }

    fun updateMaterial(material: Material) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateMaterial(material)
        }
    }

    private suspend fun checkAndPrepopulateData() {
        // Collect first emission is list is empty
        val currentList = repository.allMaterials.first()
        if (currentList.isEmpty()) {
            val items = createPrepopulationList()
            items.forEach {
                repository.insertMaterial(it)
            }
        }
    }

    private fun createPrepopulationList(): List<Material> {
        return listOf(
            // CSE Core Items
            Material(
                title = "Data Structures: Comprehensive Tree Traversals",
                description = "In-depth notes on Pre-order, In-order, Post-order & Level-order traversal algorithms with implementation details.",
                branchId = "cse_core",
                semester = 3,
                category = "Notes",
                tags = "trees, algorithms, dfs, bfs, cpp",
                content = """
========================================
DATA STRUCTURES & ALGORITHMS: TREES
========================================

1. INTRODUCTION TO BINARY TREES
A binary tree is a non-linear data structure where each node has at most two children, referred to as the left child and the right child.

2. DFS TRAVERSALS (Depth-First Search)
   a) PRE-ORDER TRAVERSAL (Root, Left, Right)
      - Visit code:
        void preOrder(Node root) {
            if (root == null) return;
            print(root.data);
            preOrder(root.left);
            preOrder(root.right);
        }
      - Use-case: Creating copies of a tree, or prefix expression notation.

   b) IN-ORDER TRAVERSAL (Left, Root, Right)
      - Visit code:
        void inOrder(Node root) {
            if (root == null) return;
            inOrder(root.left);
            print(root.data);
            inOrder(root.right);
        }
      - Use-case: Renders components of a Binary Search Tree in sorted rising order.

   c) POST-ORDER TRAVERSAL (Left, Right, Root)
      - Visit code:
        void postOrder(Node root) {
            if (root == null) return;
            postOrder(root.left);
            postOrder(root.right);
            print(root.data);
        }
      - Use-case: Deleting trees or postfix notation.

3. BFS TRAVERSAL (Breadth-First Search / Level Order)
Level-order traversal visits nodes level-by-level from top to bottom, left to right. It is implemented using a Queue.
========================================
                """.trimIndent()
            ),
            Material(
                title = "CSE Core End-Term PYQ 2024",
                description = "Official Computer Science theory questions covering Compiler Design and Automata with full marks criteria.",
                branchId = "cse_core",
                semester = 6,
                category = "PYQs",
                tags = "compiler, theory, automata, exam",
                content = """
========================================
DEPARTMENT OF COMPUTER SCIENCE & ENG
SESSION END-TERM EXAMINATION 2024
========================================
Subject: Compiler Design & TOC
Total Marks: 100 | Duration: 3 Hours

SECTION A (Attempt all questions - 2x10 = 20 Marks)
Q1. Draw the DFA that accepts binary numbers divisible by 3.
Q2. What is the role of a Lexical Analyzer? Define a Lexeme.
Q3. Explain the difference between LL(1) and LR(1) parsers.
Q4. Discuss dynamic memory allocation in compilers.

SECTION B (Attempt any three - 15x3 = 45 Marks)
Q5. Construct CLR(1) Parsing Table for the following grammar:
    S -> L = R | R
    L -> *R | id
    R -> L
Q6. Explain DAG and its role in intermediate code optimization with a concrete mathematical block.

SECTION C (Case study - 35 Marks)
Q7. Detail the complete compilation phases for code optimization of loop invariant statements.
========================================
                """.trimIndent()
            ),
            Material(
                title = "Distributed Systems Cheatsheet",
                description = "Summarized short notes on CAP Theorem, Raft Consensus, and Paxos with visual logic outlines.",
                branchId = "cse_core",
                semester = 8,
                category = "Short Notes",
                tags = "network, consensus, raft, system-design",
                content = """
========================================
DISTRIBUTED SYSTEMS SHORT REVIEW
========================================

* CAP THEOREM (Brewer's Theorem)
  States that a distributed data store can simultaneously provide at most two out of three guarantees:
  - Consistency: Every read receives the most recent write or an error.
  - Availability: Every request receives a non-error response, without guarantee of latest content.
  - Partition Tolerance: System continues despite network dropouts.

* RAFT CONSENSUS PROTOCOL
  Designed to be easily understandable, dividing state into:
  1. Leader Election: Split-vote solved using randomized timers.
  2. Log Replication: Leader receives state, forces other machines to build matching logs.
  3. Safety: If a follower's log is more complete than leader's choice, election fails.

* PAXOS BASICS
  Three roles: Proposer, Acceptor, Learner. Safe but highly complex consensus engine.
========================================
                """.trimIndent()
            ),

            // CSE AI/ML Items
            Material(
                title = "Neural Networks Under the Hood",
                description = "Basic notes on Activation functions (Sigmoid, ReLU, GELU), Backpropagation, and loss optimizers.",
                branchId = "cse_aiml",
                semester = 5,
                category = "Notes",
                tags = "ml, neural-networks, math, coding",
                content = """
========================================
ARTIFICIAL INTELLIGENCE & MACHINE LEARNING
========================================

1. ACTIVATION FUNCTIONS
   - Sigmoid: f(x) = 1 / (1 + e^-x). Range: (0, 1). Suffers from vanishing gradient problem.
   - ReLU: f(x) = max(0, x). Solves vanishing gradient on positive domain, but suffers from "Dying ReLU" issue.
   - Leaky ReLU: f(x) = max(0.01x, x). Keeps backpropagating even during negative values.

2. GRADIENT DESCENT UPDATE
   W_new = W_old - (learning_rate * dLoss/dW)

3. LOSS FUNCTIONS
   - MSE (Mean Squared Error) for regression tasks.
   - Binary Cross-Entropy for 2-class categorization.
========================================
                """.trimIndent()
            ),
            Material(
                title = "AI / ML Deep Analytics Midterm 2025",
                description = "Machine Learning optimization and regularization queries. Focuses on Ridge vs Lasso regression.",
                branchId = "cse_aiml",
                semester = 5,
                category = "PYQs",
                tags = "ml, statistics, math, regression",
                content = """
========================================
MIDTERM EXAMINATION 2025 - AI ADVANCED
========================================
Course: Machine Learning & Stat Models
Total Marks: 50 | Duration: 1.5 Hours

Q1. Contrast L1 (Lasso) and L2 (Ridge) Regularization. Mathematically write why Lasso drives coefficients to absolute zero. (15 Marks)

Q2. Compute the Gini Impurity of a split where node has 35 positive instances and 15 negative instances. (15 Marks)

Q3. Briefly write:
    - Kernel Trick in SVM.
    - Bias-Variance trade-off with clear diagrams. (20 Marks)
========================================
                """.trimIndent()
            ),

            // ECE Items
            Material(
                title = "Silicon Semiconductor Physics",
                description = "In-depth explanation of semiconductor properties, Fermi levels, depletion region and diode equation.",
                branchId = "ece",
                semester = 3,
                category = "Notes",
                tags = "semiconductor, physics, diode, circuits",
                content = """
========================================
ELECTRONICS & COMMUNICATION ENGINEERING
========================================

1. INTRINSIC vs EXTRINSIC
   - Intrinsic silicon: Pure form with carrier concentration n_i = p_i.
   - N-Type: Doped with Pentavalent elements (Phosphate) providing extra free electrons. Fermi level shifts up near conduction band.
   - P-Type: Doped with Trivalent elements (Boron) providing free holes. Fermi level drops near valence band.

2. PN DIODE EQUATION
   I = I_s * [ exp( V / (n * V_t) ) - 1 ]
   Where:
   - I_s is scale saturation current.
   - V_t is thermal voltage (approx 26mV at standard room temp).
   - n is ideality factor (1 for Germanium, 2 for Silicon).
========================================
                """.trimIndent()
            ),
            Material(
                title = "Microcontrollers & Embedded Cheat Sheet",
                description = "Summarized list of registers in 8051 and ARM architectures for fast pre-exam review.",
                branchId = "ece",
                semester = 5,
                category = "Short Notes",
                tags = "hardware, arm, assembly, microcontroller",
                content = """
========================================
MICROCONTROLLERS QUICK LOOKUP
========================================

* 8051 MICROCONTROLLER ARCHITECTURE
  - 8-bit accumulator, B registering device, Program Status Word (PSW).
  - Four register banks, each containing 8 secondary registers (R0-R7).
  - Dual 16-bit address pointers: DPTR (Data Pointer) and PC (Program Counter).

* ARM ARCHITECTURE BASE CARDS
  - Uses RISC architecture: instruction execution usually completed in single cycle.
  - Standard Register Set: R0 to R15.
    - R13: Stack Pointer (SP).
    - R14: Link Register (LR) stores return address.
    - R15: Program Counter (PC) stores current instruction address.
========================================
                """.trimIndent()
            ),

            // ME Items
            Material(
                title = "Thermodynamics Fundamentals",
                description = "Engineering notes on Carnot Cycle, First & Second Law of Thermodynamics, and Entropy equations.",
                branchId = "me",
                semester = 4,
                category = "Notes",
                tags = "energy, physics, cycles, engine",
                content = """
========================================
MECHANICAL ENGINEERING: THERMODYNAMICS
========================================

1. LAWS OF THERMODYNAMICS
   - Zeroth Law: Defines temperature and thermal equilibrium.
   - First Law: delta_U = Q - W (Conservation of energy).
   - Second Law: Heat cannot spontaneously flow from cold reservoir to hot reservoir (Clausius statement).

2. CARNOT EFFICIENCY
   eta = 1 - ( T_cold / T_hot )
   This represents the maximum theoretical conversion limit for thermal engines operating within absolute temperatures.

3. ENTROPY CHARACTERISTICS
   dS = dQ / T (for reversible changes).
   The entropy of isolated systems constantly increases over time, pointing arrow of universe.
========================================
                """.trimIndent()
            ),

            // Aerospace Items
            Material(
                title = "Aerospace Flight Dynamics Formula Sheet",
                description = "Important formulas of drag coefficient, lift coefficient, Mach number and Mach angle.",
                branchId = "aerospace",
                semester = 6,
                category = "Short Notes",
                tags = "aerodynamics, flight, physics, formula",
                content = """
========================================
AEROSPACE PROPULSION & AERODYNAMICS
========================================

* LIFT AND DRAG EQUATIONS
  L = 0.5 * rho * V^2 * S * C_L
  D = 0.5 * rho * V^2 * S * C_D
  Where:
  - rho: Air density
  - V: True airspeed
  - S: Wing reference surface area
  - C_L / C_D: Lift and Drag coefficients

* MACH NUMBER
  M = V / a
  Where 'a' is local speed of sound: a = sqrt(gamma * R * T).

* NOZZLE AREA RATIO RELATIONSHIP
  Isentropic nozzles expand flow to higher supersonic speeds by manipulating throat sizing.
========================================
                """.trimIndent()
            ),

            // CE Items
            Material(
                title = "Civil Engineering Concrete Stress PYQ 2023",
                description = "Exam papers focused on structural load bearings, compression ratings and shear limits.",
                branchId = "ce",
                semester = 5,
                category = "PYQs",
                tags = "concrete, civil, exam, load-structures",
                content = """
========================================
CIVIL STRUCTURAL ENGINEERING EXAM 2023
========================================
Course: Reinformed Concrete Mechanics
Total Marks: 100 | Duration: 3 Hours

Q1. Design a rectangular beam of sectional size 300mm x 600mm to resist a bending moment of 120 kNm under service load conditions. Use M20 concrete and Fe415 grade steel pins. (30 Marks)

Q2. Compute the cracking moment for a concrete T-beam where width is 1200mm, depth is 150mm and reinforcement details match grade 2 stress limits. (35 Marks)

Q3. Write short notes on:
    - Pre-stressed Concrete benefits over traditional bars.
    - Shear deflection limits for deep structural foundations. (35 Marks)
========================================
                """.trimIndent()
            )
        )
    }
}
