function setRequestEvent(apiPath, methodType, formId, responseContainerElementId, entityIdFieldId) {
    document.getElementById(formId).addEventListener('submit', function (event) {
        event.preventDefault();
        const formData = new FormData(this);
        const data = Object.fromEntries(formData.entries());
        const responseContainer = document.getElementById(responseContainerElementId);
        const apiPathFull = entityIdFieldId != undefined ?
            apiPath + '/' + document.getElementById(entityIdFieldId).value : apiPath;

        let responseStatus = '';

        fetch(apiPathFull, {
            method: methodType,
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify(data)
        })
            .then(response => {
                responseStatus = response.status;
                if (response.ok) {
                    return response.json();
                } else {
                    const contentType = response.headers.get('content-type');
                    if (contentType && contentType.indexOf('application/json') !== -1) {
                        return response.json().then(errorData => {
                            throw new Error(`ERROR ${response.status}: ${JSON.stringify(errorData, null, 2)}`);
                        });
                    } else {
                        return response.text().then(errorText => {
                            throw new Error(`ERROR ${response.status}: ${errorText}`);
                        });
                    }
                }
            })
            .then(data => {
                responseContainer.innerHTML = '<h3>' + methodType + ' Success:</h3><h5>' + responseStatus + '</h5><pre>' + JSON.stringify(data, null, 2) + '</pre>';
                // this.reset();
            })
            .catch(error => {
                let errorMessage = error.message;
                try {
                    const parsedError = JSON.parse(error.message);
                    errorMessage = JSON.stringify(parsedError, null, 2);
                } catch (e) {
                }
                responseContainer.innerHTML = '<h3>' + methodType + ' Failure:</h3><h5>' + responseStatus + '</h5><pre>' + error.message + '</pre>';
                // this.reset();
            });
    });
};


function setParameterEvent(apiPath, methodType, formId, entityIdFieldId, responseContainerElementId) {
    const pathLabel = document.createElement('label');
    pathLabel.innerText = apiPath + '/';
    document.getElementById(formId).insertBefore(pathLabel, document.getElementById(entityIdFieldId));
    let responseStatus = '';

    document.getElementById(formId).addEventListener('submit', function (event) {
        const apiPathFull = apiPath + '/' + document.getElementById(entityIdFieldId).value;
        event.preventDefault();
        const formData = new FormData(this);
        const data = Object.fromEntries(formData.entries());
        const responseContainer = document.getElementById(responseContainerElementId);

        fetch(apiPathFull, { method: methodType })
            .then(response => {
                responseStatus = response.status;
                if (response.ok) {
                    return response.json();
                } else {
                    const contentType = response.headers.get('content-type');
                    if (contentType && contentType.indexOf('application/json') !== -1) {
                        return response.json().then(errorData => {
                            throw new Error(`ERROR ${response.status}: ${JSON.stringify(errorData, null, 2)}`);
                        });
                    } else {
                        return response.text().then(errorText => {
                            throw new Error(`ERROR ${response.status}: ${errorText}`);
                        });
                    }
                }
            })
            .then(data => {
                responseContainer.innerHTML = '<h3>' + methodType + ' Success:</h3><h5>' + responseStatus + '</h5><pre>' + JSON.stringify(data, null, 2) + '</pre>';
            })
            .catch(error => {
                let errorMessage = error.message;
                try {
                    const parsedError = JSON.parse(error.message);
                    errorMessage = JSON.stringify(parsedError, null, 2);
                } catch (e) {
                }
                responseContainer.innerHTML = '<h3>' + methodType + ' Failure:</h3><h5>' + responseStatus + '</h5><pre>' + error.message + '</pre>';
            });
    });
};