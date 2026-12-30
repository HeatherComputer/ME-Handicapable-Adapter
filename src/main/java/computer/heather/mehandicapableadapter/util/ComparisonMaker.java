package computer.heather.mehandicapableadapter.util;

import appeng.api.networking.IGridConnection;
import appeng.api.networking.IGridNode;
import appeng.me.GridNode;

public class ComparisonMaker {
    
    public static boolean hasActualConnection(Object ignored, Object foundNodeObject, GridNode localNode) {

        GridNode foundNode = (GridNode) foundNodeObject;
        
        boolean hasConnection = hasConnectionTo(localNode, foundNode) || hasConnectionTo(foundNode, localNode);
        System.out.println("Has connection: " + hasConnection);
        return hasConnection;

    }
    

    //replication of ae2's own duplicate check.
    private static boolean hasConnectionTo(IGridNode from, IGridNode to) {
        for (IGridConnection connection : from.getConnections()) {
            if (connection.a() == to || connection.b() == to) {
                return true;
            }
        }

        return false;
    }
}
