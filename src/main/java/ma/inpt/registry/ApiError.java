package ma.inpt.registry;
class ApiError extends RuntimeException {
 final int status; final String code;
 ApiError(int status,String code,String message){super(message);this.status=status;this.code=code;}
 static ApiError body(String m){return new ApiError(400,"BODY_NOT_VALID",m);}
 static ApiError params(String m){return new ApiError(400,"PARAMS_NOT_VALID",m);}
 static ApiError missing(String m){return new ApiError(404,"RESOURCE_NOT_FOUND",m);}
}
