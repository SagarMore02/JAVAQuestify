// Read examId from URL query param
const urlParams = new URLSearchParams(window.location.search);
const examIdParam = urlParams.get('examId') || urlParams.get('examID');
const examIdForRequest = examIdParam ? parseInt(examIdParam) : null;

let currentQuestionIndex = 0;
let questions = [];
let userAnswers = [];
let examId;

const questionId = document.getElementById("question-id");
const questionText = document.getElementById("question-text");
const optionsContainer = document.getElementById("options");
const prevButton = document.getElementById("prev-button");
const nextButton = document.getElementById("next-button");
const saveButton = document.getElementById("save-button");
const submitButton = document.getElementById("submit-button");
const progressContainer = document.getElementById("progress-container");

const timerDisplay = document.getElementById("time-left");
const progressBar = document.getElementById("timer-bar");

async function fetchQuestions() {
    try {
        const response = await fetch('/get-questions', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ examId: examIdForRequest })
        });

        if (!response.ok) {
            console.error(`Fetch error: ${response.status} ${response.statusText}`);
            throw new Error(`Error: ${response.statusText}`);
        }

        const data = await response.json();
        console.log(data);
        examId = data.examId;
        questions = data.questions;
        console.log("===Questions=======>", questions);

        userAnswers = new Array(questions.length).fill(null);

        displayQuestion(currentQuestionIndex);
        startTimerWithEndTime(data.exam_end_time);
        generateProgressButtons();

    } catch (error) {
        console.error('Error fetching questions:', error);
    }
}

function generateProgressButtons() {
    progressContainer.innerHTML = '';

    questions.forEach((_, index) => {
        const button = document.createElement('button');
        button.textContent = index + 1;
        button.classList.add('progress-btn');

        button.addEventListener('click', () => {
            saveAnswer();
            currentQuestionIndex = index;
            displayQuestion(currentQuestionIndex);
            updateActiveButton();
        });

        progressContainer.appendChild(button);
    });

    updateActiveButton();
}

function updateActiveButton() {
    const buttons = progressContainer.querySelectorAll('.progress-container');
    buttons.forEach((button, index) => {
        button.classList.remove('active');
        if (index === currentQuestionIndex) {
            button.classList.add('active');
        }

        if (userAnswers[index] !== null) {
            button.classList.add('completed');
        } else {
            button.classList.remove('completed');
        }
    });
}

function startTimerWithEndTime(examEndTime) {
    const [hours, minutes, seconds] = examEndTime.split(':').map(Number);
    const endTime = new Date();
    endTime.setHours(hours, minutes, seconds, 0);

    const startTime = Date.now();
    const duration = (endTime - startTime) / 1000;

    let timeLeft = duration;

    const timerInterval = setInterval(() => {
        if (timeLeft <= 0) {
            clearInterval(timerInterval);
            timerDisplay.textContent = "Time's up!";
            progressBar.style.transform = "scaleX(0)";
            submitExam();
        } else {
            timeLeft--;

            const hoursLeft = Math.floor(timeLeft / 3600);
            const totalMinutes = Math.floor((timeLeft % 3600) / 60);
            const totalSeconds = Math.floor(timeLeft % 60);

            timerDisplay.textContent = `${hoursLeft}:${totalMinutes < 10 ? '0' : ''}${totalMinutes}:${totalSeconds < 10 ? '0' : ''}${totalSeconds}`;

            const progressPercentage = timeLeft / duration;
            progressBar.style.transform = `scaleX(${progressPercentage})`;
        }
    }, 1000);
}

let sc = 0;
async function submitExam() {
    console.log("Calling Submit", sc++);
    await fetch('/submitTest', {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ examId: examIdForRequest })
    })
    .then(response => {
        if (!response.ok) {
            throw new Error('Network response was not ok');
        }
        return response.json();
    })
    .then(data => {
        console.log('Success:', data);
    })
    .catch(error => {
        console.error('Error:', error);
    });

    saveAnswer();
    document.getElementById("quiz").style.display = "none";
    document.getElementById("result").style.display = "block";
    window.opener && window.opener.location.reload();
    window.close();
}

function displayQuestion(index) {
    const currentQuestion = questions[index];
    questionId.textContent = currentQuestion.id;
    questionText.textContent = currentQuestion.question;

    optionsContainer.innerHTML = '';
    console.log("*****");
    currentQuestion.options.forEach((option, i) => {
        console.log("Logging I", i);
        console.log("Logging option", option);
        if (option === null || option === "NULL") return;
        const optionLabel = document.createElement("label");
        const optionInput = document.createElement("input");
        optionInput.type = "radio";
        optionInput.name = "option";
        optionInput.value = option;

        const optionLetter = String.fromCharCode(65 + i);
        optionInput.setAttribute("data-option-letter", optionLetter);

        if (userAnswers[index] === option) {
            optionInput.checked = true;
        }

        optionLabel.appendChild(optionInput);
        optionLabel.appendChild(document.createTextNode(`${optionLetter}: ${option}`));
        optionsContainer.appendChild(optionLabel);
        optionsContainer.appendChild(document.createElement("br"));
    });

    prevButton.disabled = index === 0;

    if (index === questions.length - 1) {
        nextButton.style.display = "none";
        submitButton.style.display = "inline-block";
    } else {
        nextButton.style.display = "inline-block";
        submitButton.style.display = "none";
    }

    updateActiveButton();
}

function updateProgress() {
    questions.forEach((_, index) => {
        const progressItem = document.getElementById('progress-container');
        if (userAnswers[index] !== null) {
            progressItem.classList.add('completed');
        } else {
            progressItem.classList.remove('completed');
        }
    });
}

function saveAnswer() {
    const selectedOption = document.querySelector('input[name="option"]:checked');

    if (selectedOption) {
        userAnswers[currentQuestionIndex] = selectedOption.value;

        const selectedOptionLetter = selectedOption.getAttribute("data-option-letter");
        const qId = questions[currentQuestionIndex].id;

        const selAnswer = "option" + selectedOptionLetter;
        console.log(`Question ID: ${qId}, Selected Option: ${selAnswer}`);

        const data = {
            examId: examIdForRequest,
            questionId: qId,
            selAnswer: selAnswer
        };

        fetch('/InsertAttempt', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(data)
        })
        .then(response => {
            if (!response.ok) {
                throw new Error('Network response was not ok');
            }
            return response.json();
        })
        .then(data => {
            console.log('Success:', data);
        })
        .catch(error => {
            console.error('Error:', error);
            alert('Error submitting attempt. Please try again.');
        });

        updateProgress();

    } else {
        userAnswers[currentQuestionIndex] = null;
    }
}

prevButton.addEventListener("click", (e) => {
    e.preventDefault();
    saveAnswer();
    if (currentQuestionIndex > 0) {
        currentQuestionIndex--;
        displayQuestion(currentQuestionIndex);
    }
});

nextButton.addEventListener("click", (e) => {
    e.preventDefault();
    saveAnswer();
    if (currentQuestionIndex < questions.length - 1) {
        currentQuestionIndex++;
        displayQuestion(currentQuestionIndex);
    }
});

saveButton.addEventListener("click", (e) => {
    e.preventDefault();
    saveAnswer();
    console.log(userAnswers);
});

submitButton.addEventListener("click", (e) => {
    e.preventDefault();
    submitExam();
});

document.getElementById("home-button").addEventListener("click", function() {
    window.location.href = "applicantDash.html";
});

window.addEventListener("beforeunload", async (event) => {
    console.log("Tab or window is being closed!");
    if (submitprocess) await submitExam();
    submitprocess = false;
});

let count = 0;
let submitprocess = true;

window.addEventListener("blur", (event) => {
    count++;
});

window.addEventListener("focus", async (event) => {
    if (count == 4) {
        await submitExam();
        submitprocess = false;
        window.close();
    }
});

fetchQuestions();
