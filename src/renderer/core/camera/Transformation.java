package renderer.core.camera;

import renderer.algebra.Matrix;
import renderer.algebra.SizeMismatchException;
import renderer.algebra.Vector;


/**
 * The Transformation class represents a transformation in 3D space.
 * author: cdehais
 */
public class Transformation {

    /**
     * The world to camera matrix.
     */
    private Matrix worldToCamera;
    /**
     * The 3x4 projection matrix.
     */
    private Matrix projection;
    /**
     * The 3x3 calibration matrix.
     */
    private Matrix calibration;

    /**
     * Creates a new Transformation object.
     */
    public Transformation() {
        final int w2cDim = 4;
        worldToCamera = Matrix.createIdentity("W2C", w2cDim);
        final int projRows = 3;
        final int projCols = 4;
        projection = new Matrix("P", projRows, projCols);
        final int calibDim = 3;
        calibration = Matrix.createIdentity("K", calibDim);
    }

    /**
     * Sets the lookAt transformation.
     * @param eye a 3D vector representing the eye position
     * @param lookAtPoint a 3D vector representing the point to look at
     * @param up a 3D vector representing the up direction
     */
    public void setLookAt(final Vector eye, final Vector lookAtPoint, final Vector up) {
        try {
            // compute rotation
            // TODO
            Vector z = lookAtPoint.subtract(eye).normalize();
            Vector x = up.cross(z).normalize();
            Vector y = z.cross(x);


            Vector Rx = new Vector(4);
            Rx.set(0, x.get(0));
            Rx.set(1, x.get(1));
            Rx.set(2, x.get(2));
            

            Vector Ry = new Vector(4);
            Ry.set(0, y.get(0));
            Ry.set(1, y.get(1));
            Ry.set(2, y.get(2));


            Vector Rz = new Vector(4);
            Rz.set(0, z.get(0));
            Rz.set(1, z.get(1));
            Rz.set(2, z.get(2));

            



            // compute translation
            // TODO





            // T = -R*eye

            double tx = -x.dot(eye);
            double ty = -y.dot(eye);
            double tz = -z.dot(eye);

            Vector T = new Vector(4);
            T.set(0, tx);
            T.set(1, ty);
            T.set(2, tz);
            T.set(3,1);





            worldToCamera.setRow(0, Rx);
            worldToCamera.setRow(1, Ry);
            worldToCamera.setRow(2, Rz);
            worldToCamera.setCol(3,T);



        } catch (Exception e) {
            e.printStackTrace();
        }

        System.out.println("Modelview matrix:\n" + worldToCamera);
    }

    /**
     * Sets the projection matrix.
     */
    public void setProjection() {
        // TODO

        this.projection.setRow(0, new Vector(1, 0, 0, 0));
        this.projection.setRow(1, new Vector(0, 1, 0, 0));
        this.projection.setRow(2, new Vector(0, 0, 1, 0));




        System.out.println("Projection matrix:\n" + projection);
    }

    /**
     * Sets the calibration matrix.
     * @param focal the focal length
     * @param width the width of the image
     * @param height the height of the image
     */
    public void setCalibration(double focal, double width, double height) {

        // TODO

        this.calibration.setRow(0, new Vector(focal, 0, width/2));
        this.calibration.setRow(1, new Vector(0, focal, height/2));
        this.calibration.setRow(2, new Vector(0, 0, 1));





        System.out.println("Calibration matrix:\n" + calibration);
    }

    /**
     * Projects the given 3 dimensional point onto the screen.
     * The resulting Vector as its (x,y) coordinates in pixel, and its z coordinate
     * is the depth of the point in the camera coordinate system.
     * @param p a 3d vector representing a point
     * @return the projected point as a 3d vector, with (x,y) the pixel
     * coordinates and z the depth
     * @throws SizeMismatchException if the size of the input vector is not 3
     */
    public Vector projectPoint(Vector p) throws SizeMismatchException {
        // TODO

        if (p.size() != 3) {
            throw new SizeMismatchException("Input vector must be of size 3");
        }

        // 1. Passage en coordonnées homogènes (x, y, z, 1)
        Vector pHomogene = p.homogeneousPoint();

        // 2. Transformation World to Camera
        Vector pCam = worldToCamera.multiply(pHomogene);
        double depth = pCam.get(2); // On stocke la profondeur (z)

        // 3. Projection
        Vector pProj = projection.multiply(pCam);
        
        // Division perspective (on normalise par la composante w du résultat de projection)
        double w = pProj.get(2);
        Vector pNormalized = new Vector(3);
        pNormalized.set(0, pProj.get(0) / depth);
        pNormalized.set(1, pProj.get(1) / depth);
        pNormalized.set(2, 1.0);

        // 4. Calibration (3x3) * (3x1) -> Pixels
        Vector pPixel = calibration.multiply(pNormalized);

        // Résultat final : (x_pixel, y_pixel, profondeur_z)
        Vector ps = new Vector(3);
        ps.set(0, pPixel.get(0));
        ps.set(1, pPixel.get(1));
        ps.set(2, depth);
        

        

        return ps;
    }

    /**
     * Transform a vector from world to camera coordinates.
     * @param v the vector to transform
     * @return the transformed vector
     * @throws SizeMismatchException if the size of the input vector is not 3
     */
    public Vector transformVector(final Vector v) {
        // Doing nothing special here because there is no scaling
        final Matrix m = worldToCamera.getSubMatrix(0, 0, 3, 3);
        return m.multiply(v);
    }

}
