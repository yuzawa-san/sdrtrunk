/*******************************************************************************
 * sdrtrunk
 * Copyright (C) 2014-2017 Dennis Sheirer
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 *
 ******************************************************************************/
package io.github.dsheirer.edac.trellis;

import com.google.common.base.Joiner;

import java.util.Arrays;
import java.util.List;

public final class Path
{
    private final Path mParent;
    private final Node mNode;
    private final int mError;
    private final int mLength;

    /**
     * Trellis Coded Modulation (TCM) path.  Represents a sequence of nodes that traverse various time instants and
     * states across a trellis.
     *
     * Note: each node can be shared across multiple paths.  This class does not assume that any nodes are unique.
     * @param startingNode to start the path.  This node normally contains an input value of zero, but is implementation
     * specific.
     */
    public Path(Node startingNode)
    {
        this(null, startingNode, 1, 0);
    }

    /**
     * Trellis Coded Modulation (TCM) path.  Represents a sequence of nodes that traverse various time instants and
     * states across a trellis.
     *
     * Note: each node can be shared across multiple paths.  This class does not assume that any nodes are unique.
     *
     * @param parent containing the preceding node
     * @param node at the end of the path
     * @param length of the path
     * @param error accumulated over the path
     */
    private Path(Path parent, Node node, int length, int error)
    {
        this.mParent = parent;
        this.mNode = node;
        this.mLength = length;
        this.mError = error;
    }

    /**
     * Cumulative error across all nodes contained within this path.  Error value is updated as each new node is added
     * to this path.
     *
     * @return cumulative error value
     */
    public int getError()
    {
        return mError;
    }

    /**
     * The set of nodes contained in this path.
     * @return nodes
     */
    public List<Node> getNodes()
    {
        int i = mLength;
        Node[] nodes = new Node[i];
        Path current = this;
        while(current != null)
        {
          nodes[--i] = current.mNode;
          current = current.mParent;
        }
        return Arrays.asList(nodes);
    }

    /**
     * Adds the node to this path and updates the cumulative error value for this path by adding the node's error
     * value to the running error total.
     *
     * @param node to add to this path
     */
    public Path add(Node node)
    {
        return new Path(this, node, mLength + 1, mError + node.getError(mNode));
    }

    @Override
    public String toString()
    {
        return "ERR:" + getError() + " " + Joiner.on(",").join(getNodes());
    }
}
