function validateName() {

    let name = document.getElementById("name").value;

    let pattern = /^[A-Za-z ]+$/;

    if (pattern.test(name) && name.trim() !== "") {
        document.getElementById("result").innerHTML = "Valid Name";
    } 
    else {
        document.getElementById("result").innerHTML = "Invalid Name";
    }
}