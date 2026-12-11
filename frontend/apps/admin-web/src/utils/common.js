const formatDisplaySpec = (spec) => {
    var specStr = "";
    if (spec.indexOf("#") > -1) {
        let arr = spec.split("#");
        arr.forEach((res) => {
            specStr += res.split("=")[1]+' ';
        });
    } else {
        specStr = spec.split("=")[1];
    }
    return specStr;
};

const formatSpecPost = (data) => {
    var arr = [];
    Object.keys(data).forEach((key) => {
        if (!["price", "stock","state"].includes(key)) {
            arr.push(`${key}=${data[key]}`);
            delete data[key]
        }
    });
    data.spec = arr.length > 1 ? arr.join("#") : arr[0];
    return data;
};

export { formatDisplaySpec, formatSpecPost };