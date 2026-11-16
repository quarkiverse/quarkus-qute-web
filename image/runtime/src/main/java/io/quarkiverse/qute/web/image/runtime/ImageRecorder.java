package io.quarkiverse.qute.web.image.runtime;

import java.util.function.Supplier;

import io.quarkiverse.qute.web.image.runtime.model.Images;
import io.quarkus.runtime.annotations.Recorder;

@Recorder
public class ImageRecorder {

    /**
     * The images recorded by the build as a serialized resource, see {@link Images#read(String)}. Read here, at static
     * init, rather than in the supplier: a native image then runs the read during its build and keeps the graph in the
     * image heap, with no class to register for serialization and no resource to embed.
     */
    public Supplier<Images> imagesSupplier(String resource) {
        Images images = Images.read(resource);
        return () -> images;
    }
}
