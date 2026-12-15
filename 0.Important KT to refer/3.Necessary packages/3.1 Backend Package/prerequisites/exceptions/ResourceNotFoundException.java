package kw.kng.prerequisites.exceptions;

/** Requested record does not exist or is soft deleted → HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public static ResourceNotFoundException of(String entity, Object id) {
        return new ResourceNotFoundException(entity + " with id " + id + " was not found");
    }
}
