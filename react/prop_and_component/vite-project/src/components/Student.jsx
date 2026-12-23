const StudentDetails = (StudentData) => {
    return (
        <>
            <div className="border rounded p-5"> 
            this is home page
            </div>
            <p>
                <span>{StudentData.Name}</span>
                <span>{StudentData.Age}</span>
            </p>
        </>
    );
};

export default StudentDetails;