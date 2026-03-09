package renderer.core.light;

import renderer.algebra.Vector;

public class PointLight extends Light {

    /**
     * The first coordinate.
     */
    private double x;

    /**
     * The second coordinate.
     */
    private double y;

    /**
     * The third coordinate.
     */
    private double z;

    /**
     * Adds a new point light source of intensity @id at position (x, y, z)
     * to the environment.
     *
     * @param x  the x coordinate of the light source
     * @param y  the y coordinate of the light source
     * @param z  the z coordinate of the light source
     * @param id the intensity of the light source
     */
    public PointLight(double x, double y, double z, double id) {
        super(id);
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public double getContribution(Vector position, Vector normal, double[] color,
            Vector cameraPosition, double ka, double kd, double ks, double s) {
        double I = 0;

        // vector from point to camera center
        Vector e = cameraPosition.subtract(position);
        e = e.normalize();

        // vector from point to light
        Vector l = getPositionAsVector().subtract(position);
        l = l.normalize();

        // half-vector between e and l
        Vector h = e.add(l);
        h = h.normalize();
        /**I = Iambient + Idiffuse + Ispecular,
        where
        (a) Iambient = Ia · Ka;
        (b) Idiffuse = Id · Kd · cos(n, l), where n is the surface normal and l the light direction;
        (c) Ispecular = Id · Ks · coss(h, n), where h is the bisector of l and v, the view direction. */

        // diffuse contribution
        // TODO
        double I_diffuse = this.intensity * kd * normal.dot(l); 

        // specular contribution
        // TODO
        double I_specular = this.intensity * ks * Math.pow( normal.dot(h),s);
        I += I_diffuse + I_specular;

        return I;
    }

    private Vector getPositionAsVector() {
        return new Vector(x, y, z);
    }

}
