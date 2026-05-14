package com.example.myapplication

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseException
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.TimeUnit

class MainViewModel : ViewModel() {
    private val db = Firebase.firestore
    private val auth = Firebase.auth

    private val _posts = MutableStateFlow<List<SkillPost>>(emptyList())
    val posts: StateFlow<List<SkillPost>> = _posts

    private val _swaps = MutableStateFlow<List<SwapOffer>>(emptyList())
    val swaps: StateFlow<List<SwapOffer>> = _swaps

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var verificationId: String? = null

    init {
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            if (user != null) {
                _authState.value = AuthState.Authenticated(user.uid)
                listenToProfile(user.uid)
                listenToPosts()
                listenToSwaps(user.uid)
            } else {
                _authState.value = AuthState.Unauthenticated
                _userProfile.value = null
                _posts.value = emptyList()
                _swaps.value = emptyList()
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    private fun listenToPosts() {
        db.collection("posts")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .addSnapshotListener { value, error ->
                if (error != null) return@addSnapshotListener
                if (value != null) _posts.value = value.toObjects(SkillPost::class.java)
            }
    }

    private fun listenToSwaps(uid: String) {
        db.collection("swaps")
            .addSnapshotListener { value, error ->
                if (error != null) return@addSnapshotListener
                if (value != null) {
                    val allSwaps = value.toObjects(SwapOffer::class.java)
                    _swaps.value = allSwaps.filter { it.offererId == uid || it.postAuthorId == uid }
                }
            }
    }

    private fun listenToProfile(uid: String) {
        db.collection("users").document(uid)
            .addSnapshotListener { value, error ->
                if (error != null) return@addSnapshotListener
                if (value != null && value.exists()) {
                    _userProfile.value = value.toObject(UserProfile::class.java)
                }
            }
    }

    // --- Phone Auth Logic ---
    fun sendOtp(phoneNumber: String, activity: Activity, onCodeSent: () -> Unit, onError: (String) -> Unit) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    signInWithCredential(credential, onError)
                }
                override fun onVerificationFailed(e: FirebaseException) {
                    onError(e.localizedMessage ?: "Verification Failed")
                }
                override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                    verificationId = id
                    onCodeSent()
                }
            })
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    fun verifyOtp(otp: String, name: String, skill: String, isRegister: Boolean, onError: (String) -> Unit) {
        val vid = verificationId ?: return onError("Session expired")
        val credential = PhoneAuthProvider.getCredential(vid, otp)
        signInWithCredential(credential, onError, name, skill, isRegister)
    }

    // --- Email Auth Logic ---
    fun signInWithEmail(email: String, pass: String, onError: (String) -> Unit) {
        auth.signInWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (!task.isSuccessful) onError(task.exception?.localizedMessage ?: "Login Failed")
        }
    }

    fun signUpWithEmail(email: String, pass: String, name: String, skill: String, onError: (String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val uid = task.result?.user?.uid ?: return@addOnCompleteListener
                createProfile(uid, name, skill)
            } else {
                onError(task.exception?.localizedMessage ?: "Registration Failed")
            }
        }
    }

    // --- Google Auth Logic ---
    fun signInWithGoogle(credential: AuthCredential, name: String = "", skill: String = "", isRegister: Boolean = false, onError: (String) -> Unit) {
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = task.result?.user
                if (isRegister && user != null) {
                    // Check if profile exists before creating
                    db.collection("users").document(user.uid).get().addOnSuccessListener { doc ->
                        if (!doc.exists()) createProfile(user.uid, name, skill)
                    }
                }
            } else {
                onError(task.exception?.localizedMessage ?: "Google Sign-In Failed")
            }
        }
    }

    private fun signInWithCredential(credential: AuthCredential, onError: (String) -> Unit, name: String = "", skill: String = "", isRegister: Boolean = false) {
        auth.signInWithCredential(credential).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val user = task.result?.user
                if (isRegister && user != null) {
                    createProfile(user.uid, name, skill)
                }
            } else {
                onError(task.exception?.localizedMessage ?: "Sign-In Failed")
            }
        }
    }

    private fun createProfile(uid: String, name: String, skill: String) {
        val profile = UserProfile(id = uid, name = name, expertSkill = skill, trustScore = 50, skillPoints = 0)
        db.collection("users").document(uid).set(profile)
    }

    fun updateProfile(name: String, skill: String) {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).update(
            "name", name,
            "expertSkill", skill
        )
    }

    fun logout() {
        auth.signOut()
    }

    // --- Messaging and Posts Logic ---
    fun listenToMessages(swapId: String) {
        db.collection("swaps").document(swapId).collection("messages")
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.ASCENDING)
            .addSnapshotListener { value, error ->
                if (error != null) return@addSnapshotListener
                if (value != null) _messages.value = value.toObjects(ChatMessage::class.java)
            }
    }

    fun sendMessage(swapId: String, text: String) {
        val uid = auth.currentUser?.uid ?: return
        val msgRef = db.collection("swaps").document(swapId).collection("messages").document()
        val message = ChatMessage(id = msgRef.id, swapId = swapId, senderId = uid, text = text)
        msgRef.set(message)
    }

    fun postNeed(title: String, description: String, skillRequired: String) {
        val uid = auth.currentUser?.uid ?: return
        val userName = _userProfile.value?.name ?: "Unknown"
        val newPostRef = db.collection("posts").document()
        val post = SkillPost(id = newPostRef.id, authorId = uid, authorName = userName, title = title, description = description, skillRequired = skillRequired)
        newPostRef.set(post)
    }

    fun offerSwap(post: SkillPost, message: String) {
        val uid = auth.currentUser?.uid ?: return
        val userName = _userProfile.value?.name ?: "Unknown"
        val newSwapRef = db.collection("swaps").document()
        val swap = SwapOffer(
            id = newSwapRef.id,
            postId = post.id,
            postAuthorId = post.authorId,
            postAuthorName = post.authorName,
            offererId = uid,
            offererName = userName,
            message = message,
            status = "PENDING"
        )
        newSwapRef.set(swap)
    }

    fun completeSwap(swapId: String) {
        val uid = auth.currentUser?.uid ?: return

        db.collection("swaps").document(swapId).get().addOnSuccessListener { doc ->
            val swap = doc.toObject(SwapOffer::class.java) ?: return@addOnSuccessListener

            val updates = mutableMapOf<String, Any>()
            var isPostAuthor = false
            var isOfferer = false

            if (swap.postAuthorId == uid) {
                updates["postAuthorConfirmed"] = true
                isPostAuthor = true
            } else if (swap.offererId == uid) {
                updates["offererConfirmed"] = true
                isOfferer = true
            }

            if (updates.isNotEmpty()) {
                db.collection("swaps").document(swapId).update(updates).addOnSuccessListener {
                    val bothConfirmed = (isPostAuthor || swap.postAuthorConfirmed) && (isOfferer || swap.offererConfirmed)
                    if (bothConfirmed && swap.status != "COMPLETED") {
                        db.collection("swaps").document(swapId).update("status", "COMPLETED")

                        listOf(swap.postAuthorId, swap.offererId).forEach { userId ->
                            db.collection("users").document(userId).update(
                                "trustScore", FieldValue.increment(5),
                                "skillPoints", FieldValue.increment(1)
                            )
                        }
                    }
                }
            }
        }
    }
}

sealed class AuthState {
    object Loading : AuthState()
    data class Authenticated(val uid: String) : AuthState()
    object Unauthenticated : AuthState()
}
